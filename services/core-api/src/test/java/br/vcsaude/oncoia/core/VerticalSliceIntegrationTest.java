package br.vcsaude.oncoia.core;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIf;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.testcontainers.DockerClientFactory;

import com.jayway.jsonpath.JsonPath;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Import({TestcontainersConfiguration.class, TestJwtConfiguration.class})
@EnabledIf(value = "dockerAvailable", disabledReason = "Docker não está disponível neste ambiente")
class VerticalSliceIntegrationTest {

    static boolean dockerAvailable() {
        try {
            return DockerClientFactory.instance().isDockerAvailable();
        } catch (Exception ex) {
            return false;
        }
    }

    private static final UUID HMS = UUID.fromString("11111111-1111-4111-8111-111111111111");
    private static final UUID UES = UUID.fromString("22222222-2222-4222-8222-222222222222");

    @Autowired
    MockMvc mockMvc;

    @Test
    void reviewerFlowCreatesAssessmentReviewAndQueue() throws Exception {
        mockMvc.perform(get("/api/v1/me").with(reviewer()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").exists());

        MvcResult created = mockMvc.perform(post("/api/v1/patients")
                        .with(reviewer())
                        .header("X-Organization-Id", HMS.toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"displayName":"Participante Sintetica A","birthYear":1958,"sex":"FEMALE"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.synthetic").value(true))
                .andReturn();
        String patientId = JsonPath.read(created.getResponse().getContentAsString(), "$.id");

        mockMvc.perform(post("/api/v1/patients/" + patientId + "/symptoms")
                        .with(reviewer())
                        .header("X-Organization-Id", HMS.toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"code":"BREAST_LUMP","description":"Nódulo sintético","observedOn":"%s"}
                                """.formatted(LocalDate.now().minusDays(12))))
                .andExpect(status().isCreated());

        MvcResult assessed = mockMvc.perform(post("/api/v1/patients/" + patientId + "/risk-assessments")
                        .with(reviewer())
                        .header("X-Organization-Id", HMS.toString()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.modelVersion").value("0.1.0-demo"))
                .andExpect(jsonPath("$.clinicalDisclaimer").exists())
                .andExpect(jsonPath("$.demoDisclaimer").exists())
                .andReturn();
        String assessmentId = JsonPath.read(assessed.getResponse().getContentAsString(), "$.id");

        mockMvc.perform(post("/api/v1/risk-assessments/" + assessmentId + "/reviews")
                        .with(reviewer())
                        .header("X-Organization-Id", HMS.toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"decision":"OVERRIDE","finalPriority":"HIGH"}
                                """))
                .andExpect(status().isUnprocessableEntity());

        mockMvc.perform(post("/api/v1/risk-assessments/" + assessmentId + "/reviews")
                        .with(reviewer())
                        .header("X-Organization-Id", HMS.toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"decision":"CONFIRM","justification":"Concordância da revisão humana no laboratório sintético."}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("REVIEWED"));

        mockMvc.perform(get("/api/v1/queues").with(reviewer()).header("X-Organization-Id", HMS.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").exists());

        mockMvc.perform(get("/api/v1/audit-events").with(auditor()).header("X-Organization-Id", HMS.toString()))
                .andExpect(status().isOk());
    }

    @Test
    void doesNotLeakPatientAcrossOrganizations() throws Exception {
        MvcResult created = mockMvc.perform(post("/api/v1/patients")
                        .with(reviewer())
                        .header("X-Organization-Id", HMS.toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"displayName":"Participante Isolado","birthYear":1970,"sex":"FEMALE"}
                                """))
                .andExpect(status().isCreated())
                .andReturn();
        String patientId = JsonPath.read(created.getResponse().getContentAsString(), "$.id");

        mockMvc.perform(get("/api/v1/patients/" + patientId)
                        .with(reviewer())
                        .header("X-Organization-Id", UES.toString()))
                .andExpect(status().isNotFound());
    }

    @Test
    void researcherCannotReview() throws Exception {
        mockMvc.perform(post("/api/v1/patients")
                        .with(researcher())
                        .header("X-Organization-Id", HMS.toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"displayName":"Sem permissão de cadastro","birthYear":1960,"sex":"FEMALE"}
                                """))
                .andExpect(status().isForbidden());
    }

    @Test
    void assessmentAbstainsWhenCriticalFieldsMissing() throws Exception {
        MvcResult created = mockMvc.perform(post("/api/v1/patients")
                        .with(reviewer())
                        .header("X-Organization-Id", HMS.toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"displayName":"Participante Incompleto"}
                                """))
                .andExpect(status().isCreated())
                .andReturn();
        String patientId = JsonPath.read(created.getResponse().getContentAsString(), "$.id");

        mockMvc.perform(post("/api/v1/patients/" + patientId + "/risk-assessments")
                        .with(reviewer())
                        .header("X-Organization-Id", HMS.toString()))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("ABSTAINED"))
                .andExpect(jsonPath("$.abstentionReason").value("INSUFFICIENT_CRITICAL_FIELDS"))
                .andExpect(jsonPath("$.suggestedPriority").value("MANUAL_REVIEW"))
                .andExpect(jsonPath("$.criticalFieldsMissing").isArray());
    }

    @Test
    void authProvidersArePublic() throws Exception {
        mockMvc.perform(get("/api/v1/auth/providers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.local").value(true))
                .andExpect(jsonPath("$.google").value(false))
                .andExpect(jsonPath("$.microsoft").value(false));
    }

    private static org.springframework.test.web.servlet.request.RequestPostProcessor reviewer() {
        return jwt().jwt(jwt -> jwt.subject("reviewer-1").claim("preferred_username", "revisor")
                        .claim("roles", List.of("CLINICAL_REVIEWER", "AUDITOR")))
                .authorities(new SimpleGrantedAuthority("ROLE_CLINICAL_REVIEWER"), new SimpleGrantedAuthority("ROLE_AUDITOR"));
    }

    private static org.springframework.test.web.servlet.request.RequestPostProcessor auditor() {
        return jwt().jwt(jwt -> jwt.subject("auditor-1").claim("preferred_username", "auditor")
                        .claim("roles", List.of("AUDITOR")))
                .authorities(new SimpleGrantedAuthority("ROLE_AUDITOR"));
    }

    private static org.springframework.test.web.servlet.request.RequestPostProcessor researcher() {
        return jwt().jwt(jwt -> jwt.subject("research-1").claim("preferred_username", "pesquisador")
                        .claim("roles", List.of("RESEARCHER")))
                .authorities(new SimpleGrantedAuthority("ROLE_RESEARCHER"));
    }
}
