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
class ResearchRehearsalIntegrationTest {

    static boolean dockerAvailable() {
        try {
            return DockerClientFactory.instance().isDockerAvailable();
        } catch (Exception ex) {
            return false;
        }
    }

    private static final UUID HMS = UUID.fromString("11111111-1111-4111-8111-111111111111");
    private static final String SEEDED = "88888888-8888-4888-8888-888888888888";

    @Autowired
    MockMvc mockMvc;

    @Test
    void gateBlocksRealDataAndSilentCare() throws Exception {
        mockMvc.perform(get("/api/v1/research/gate").with(researcher()).header("X-Organization-Id", HMS.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.realDataAllowed").value(false))
                .andExpect(jsonPath("$.silentCareFlowAllowed").value(false))
                .andExpect(jsonPath("$.syntheticRehearsalAllowed").value(true));
    }

    @Test
    void realDataProtocolIsRejected() throws Exception {
        mockMvc.perform(post("/api/v1/research/protocols")
                        .with(researcher())
                        .header("X-Organization-Id", HMS.toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Protocolo real","inclusionNote":"não","realData":true}
                                """))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.title").value("real-data-blocked"));
    }

    @Test
    void syntheticCohortFreezeQualityAndSilentStayInvisible() throws Exception {
        MvcResult cohort = mockMvc.perform(post("/api/v1/research/protocols/" + SEEDED + "/cohorts")
                        .with(researcher())
                        .header("X-Organization-Id", HMS.toString())
                        .header("Idempotency-Key", "cohort-hms-1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.synthetic").value(true))
                .andReturn();
        String cohortId = JsonPath.read(cohort.getResponse().getContentAsString(), "$.id");

        mockMvc.perform(post("/api/v1/research/cohorts/" + cohortId + "/freeze")
                        .with(researcher())
                        .header("X-Organization-Id", HMS.toString())
                        .header("Idempotency-Key", "freeze-hms-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("FROZEN"));

        mockMvc.perform(post("/api/v1/research/cohorts/" + cohortId + "/freeze")
                        .with(researcher())
                        .header("X-Organization-Id", HMS.toString())
                        .header("Idempotency-Key", "freeze-hms-1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("FROZEN"));

        mockMvc.perform(get("/api/v1/research/cohorts/" + cohortId + "/quality")
                        .with(researcher())
                        .header("X-Organization-Id", HMS.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.syntheticOnly").value(true))
                .andExpect(jsonPath("$.members").value(org.hamcrest.Matchers.greaterThan(0)));

        mockMvc.perform(get("/api/v1/research/cohorts/" + cohortId + "/equity")
                        .with(researcher())
                        .header("X-Organization-Id", HMS.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.disclaimer").exists());

        mockMvc.perform(get("/api/v1/research/cohorts/" + cohortId + "/temporal")
                        .with(researcher())
                        .header("X-Organization-Id", HMS.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.arms").isArray())
                .andExpect(jsonPath("$.disclaimer").exists());

        mockMvc.perform(get("/api/v1/research/cohorts/" + cohortId + "/external")
                        .with(researcher())
                        .header("X-Organization-Id", HMS.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sites").isArray());

        MvcResult queues = mockMvc.perform(get("/api/v1/queues")
                        .with(researcher())
                        .header("X-Organization-Id", HMS.toString()))
                .andExpect(status().isOk())
                .andReturn();
        String queueId = JsonPath.read(queues.getResponse().getContentAsString(), "$[0].id");
        MvcResult before = mockMvc.perform(get("/api/v1/queues/" + queueId + "/entries")
                        .with(reviewer())
                        .header("X-Organization-Id", HMS.toString()))
                .andExpect(status().isOk())
                .andReturn();
        int queueBefore = JsonPath.parse(before.getResponse().getContentAsString()).read("$.length()");

        mockMvc.perform(post("/api/v1/research/cohorts/" + cohortId + "/silent-evaluations")
                        .with(researcher())
                        .header("X-Organization-Id", HMS.toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.visibleToCare").value(false))
                .andExpect(jsonPath("$.synthetic").value(true))
                .andExpect(jsonPath("$.predictionCount").value(org.hamcrest.Matchers.greaterThan(0)));

        mockMvc.perform(get("/api/v1/queues/" + queueId + "/entries")
                        .with(reviewer())
                        .header("X-Organization-Id", HMS.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(queueBefore));
    }

    @Test
    void silentRunInterruptsWhenMostMembersAbstain() throws Exception {
        for (int i = 0; i < 3; i++) {
            mockMvc.perform(post("/api/v1/patients")
                            .with(steward())
                            .header("X-Organization-Id", HMS.toString())
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"displayName\":\"Abstencao " + i + "\",\"sex\":\"OTHER\"}"))
                    .andExpect(status().isCreated());
        }

        MvcResult protocol = mockMvc.perform(post("/api/v1/research/protocols")
                        .with(researcher())
                        .header("X-Organization-Id", HMS.toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Ensaio abstencao","inclusionNote":"somente OTHER incompleto","realData":false}
                                """))
                .andExpect(status().isCreated())
                .andReturn();
        String protocolId = JsonPath.read(protocol.getResponse().getContentAsString(), "$.id");

        MvcResult cohort = mockMvc.perform(post("/api/v1/research/protocols/" + protocolId + "/cohorts")
                        .with(researcher())
                        .header("X-Organization-Id", HMS.toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"sex\":\"OTHER\"}"))
                .andExpect(status().isCreated())
                .andReturn();
        String cohortId = JsonPath.read(cohort.getResponse().getContentAsString(), "$.id");

        mockMvc.perform(post("/api/v1/research/cohorts/" + cohortId + "/freeze")
                        .with(researcher())
                        .header("X-Organization-Id", HMS.toString()))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/v1/research/cohorts/" + cohortId + "/silent-evaluations")
                        .with(researcher())
                        .header("X-Organization-Id", HMS.toString())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.visibleToCare").value(false))
                .andExpect(jsonPath("$.status").value("INTERRUPTED"))
                .andExpect(jsonPath("$.interruptionReason").value("ABSTENTION_RATE_ABOVE_THRESHOLD"));
    }

    private static org.springframework.test.web.servlet.request.RequestPostProcessor researcher() {
        return jwt().jwt(jwt -> jwt.subject("researcher-1").claim("preferred_username", "pesquisador")
                        .claim("roles", List.of("RESEARCHER")))
                .authorities(new SimpleGrantedAuthority("ROLE_RESEARCHER"));
    }

    private static org.springframework.test.web.servlet.request.RequestPostProcessor reviewer() {
        return jwt().jwt(jwt -> jwt.subject("reviewer-research").claim("preferred_username", "revisor")
                        .claim("roles", List.of("CLINICAL_REVIEWER")))
                .authorities(new SimpleGrantedAuthority("ROLE_CLINICAL_REVIEWER"));
    }

    private static org.springframework.test.web.servlet.request.RequestPostProcessor steward() {
        return jwt().jwt(jwt -> jwt.subject("steward-research").claim("preferred_username", "dados")
                        .claim("roles", List.of("DATA_STEWARD")))
                .authorities(new SimpleGrantedAuthority("ROLE_DATA_STEWARD"));
    }
}
