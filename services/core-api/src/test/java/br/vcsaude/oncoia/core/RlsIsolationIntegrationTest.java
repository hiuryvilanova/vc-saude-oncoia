package br.vcsaude.oncoia.core;

import static org.assertj.core.api.Assertions.assertThat;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIf;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.testcontainers.DockerClientFactory;
import org.testcontainers.postgresql.PostgreSQLContainer;

@SpringBootTest
@ActiveProfiles("test")
@Import({TestcontainersConfiguration.class, TestJwtConfiguration.class})
@EnabledIf(value = "dockerAvailable", disabledReason = "Docker não está disponível neste ambiente")
class RlsIsolationIntegrationTest {

    static boolean dockerAvailable() {
        try {
            return DockerClientFactory.instance().isDockerAvailable();
        } catch (Exception ex) {
            return false;
        }
    }

    private static final UUID HMS = UUID.fromString("11111111-1111-4111-8111-111111111111");
    private static final UUID UES = UUID.fromString("22222222-2222-4222-8222-222222222222");
    private static final String APP_USER = "oncoia_app";
    private static final String APP_PASSWORD = "oncoia_app_local_change_me";

    @Autowired
    PostgreSQLContainer postgres;

    @Test
    void appRoleIsFailClosedWithoutTenantAndIsolatesOrganizations() throws Exception {
        String url = postgres.getJdbcUrl();

        try (Connection connection = DriverManager.getConnection(url, APP_USER, APP_PASSWORD);
                Statement statement = connection.createStatement();
                ResultSet resultSet = statement.executeQuery("SELECT count(*) FROM patient")) {
            resultSet.next();
            assertThat(resultSet.getLong(1))
                    .as("sem app.organization_id o RLS deve ocultar todas as linhas")
                    .isZero();
        }

        List<String> hms = pseudonymsFor(url, HMS);
        List<String> ues = pseudonymsFor(url, UES);

        assertThat(hms).contains("SYN-DEMO01", "SYN-INCOMP", "SYN-OOD", "SYN-DELAY");
        assertThat(hms).doesNotContain("SYN-UES01");
        assertThat(ues).containsExactly("SYN-UES01");
    }

    private static List<String> pseudonymsFor(String url, UUID organizationId) throws Exception {
        try (Connection connection = DriverManager.getConnection(url, APP_USER, APP_PASSWORD)) {
            try (PreparedStatement config = connection.prepareStatement(
                    "SELECT set_config('app.organization_id', ?, false)")) {
                config.setString(1, organizationId.toString());
                config.execute();
            }
            try (Statement statement = connection.createStatement();
                    ResultSet resultSet = statement.executeQuery("SELECT pseudonym FROM patient ORDER BY pseudonym")) {
                List<String> values = new ArrayList<>();
                while (resultSet.next()) {
                    values.add(resultSet.getString(1));
                }
                return values;
            }
        }
    }
}
