package br.vcsaude.oncoia.core;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIf;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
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
class ImportInteropIntegrationTest {

    static boolean dockerAvailable() {
        try {
            return DockerClientFactory.instance().isDockerAvailable();
        } catch (Exception ex) {
            return false;
        }
    }

    private static final UUID HMS = UUID.fromString("11111111-1111-4111-8111-111111111111");

    @Autowired
    MockMvc mockMvc;

    @Test
    void csvRejectsMissingNameAndAcceptsValidRow() throws Exception {
        mockMvc.perform(post("/api/v1/imports")
                        .with(steward())
                        .header("X-Organization-Id", HMS.toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"format":"CSV","sourceSystem":"SYNTHETIC-IMPORT",
                                 "payload":"displayName,birthYear,sex\\n,1970,FEMALE\\nParticipante CSV,1961,FEMALE"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.acceptedCount").value(1))
                .andExpect(jsonPath("$.rejectedCount").value(1))
                .andExpect(jsonPath("$.synthetic").value(true))
                .andExpect(jsonPath("$.issues[0].code").value("MISSING_DISPLAY_NAME"));
    }

    @Test
    void jsonImportAcceptsSyntheticRow() throws Exception {
        mockMvc.perform(post("/api/v1/imports")
                        .with(steward())
                        .header("X-Organization-Id", HMS.toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"format":"JSON","sourceSystem":"SYNTHETIC-IMPORT",
                                 "payload":"[{\\"displayName\\":\\"Participante JSON\\",\\"birthYear\\":1962,\\"sex\\":\\"FEMALE\\"}]"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.acceptedCount").value(1))
                .andExpect(jsonPath("$.rejectedCount").value(0))
                .andExpect(jsonPath("$.synthetic").value(true));
    }

    @Test
    void fhirImportAcceptsSyntheticPatient() throws Exception {
        mockMvc.perform(post("/api/v1/imports")
                        .with(steward())
                        .header("X-Organization-Id", HMS.toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"format":"FHIR","sourceSystem":"SYNTHETIC-IMPORT",
                                 "payload":"{\\"resourceType\\":\\"Patient\\",\\"name\\":[{\\"text\\":\\"Participante FHIR\\"}],\\"birthDate\\":\\"1959-01-01\\",\\"gender\\":\\"female\\"}"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.acceptedCount").value(1))
                .andExpect(jsonPath("$.rejectedCount").value(0))
                .andExpect(jsonPath("$.synthetic").value(true));
    }

    @Test
    void fhirExportIsSyntheticPatient() throws Exception {
        MvcResult created = mockMvc.perform(post("/api/v1/patients")
                        .with(reviewer())
                        .header("X-Organization-Id", HMS.toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"displayName":"FHIR Sintetico","birthYear":1958,"sex":"FEMALE"}
                                """))
                .andExpect(status().isCreated())
                .andReturn();
        String id = JsonPath.read(created.getResponse().getContentAsString(), "$.id");

        mockMvc.perform(get("/api/v1/patients/" + id + "/fhir")
                        .with(reviewer())
                        .header("X-Organization-Id", HMS.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.resourceType").value("Patient"))
                .andExpect(jsonPath("$.meta.tag[0].code").value("synthetic"))
                .andExpect(jsonPath("$.name[0].text").value("FHIR Sintetico"));
    }

    @Test
    void dicomwebIsDisabled() throws Exception {
        mockMvc.perform(get("/api/v1/dicomweb/status").with(steward()).header("X-Organization-Id", HMS.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.enabled").value(false))
                .andExpect(jsonPath("$.relationalPersistence").value(false));
    }

    @Test
    void modelRegistryListsDummyAndLogreg() throws Exception {
        mockMvc.perform(get("/api/v1/models").with(reviewer()).header("X-Organization-Id", HMS.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.modelKey=='breast-research-dummy')]").exists())
                .andExpect(jsonPath("$[?(@.modelKey=='breast-research-logreg')]").exists())
                .andExpect(jsonPath("$[0].disclaimer").exists());
    }

    @Test
    void logregModelIsLabeled() throws Exception {
        MvcResult created = mockMvc.perform(post("/api/v1/patients")
                        .with(reviewer())
                        .header("X-Organization-Id", HMS.toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"displayName":"Logreg Sintetico","birthYear":1950,"sex":"FEMALE"}
                                """))
                .andExpect(status().isCreated())
                .andReturn();
        String id = JsonPath.read(created.getResponse().getContentAsString(), "$.id");

        mockMvc.perform(post("/api/v1/patients/" + id + "/risk-assessments")
                        .with(reviewer())
                        .header("X-Organization-Id", HMS.toString())
                        .param("modelKey", "breast-research-logreg"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.modelId").value("breast-research-logreg"))
                .andExpect(jsonPath("$.modelVersion").value("0.1.0-demo"))
                .andExpect(jsonPath("$.demoDisclaimer").exists());
    }

    private static org.springframework.test.web.servlet.request.RequestPostProcessor steward() {
        return jwt().jwt(jwt -> jwt.subject("steward-1").claim("preferred_username", "dados")
                        .claim("roles", List.of("DATA_STEWARD")))
                .authorities(new SimpleGrantedAuthority("ROLE_DATA_STEWARD"));
    }

    private static org.springframework.test.web.servlet.request.RequestPostProcessor reviewer() {
        return jwt().jwt(jwt -> jwt.subject("reviewer-interop").claim("preferred_username", "revisor")
                        .claim("roles", List.of("CLINICAL_REVIEWER")))
                .authorities(new SimpleGrantedAuthority("ROLE_CLINICAL_REVIEWER"));
    }
}
