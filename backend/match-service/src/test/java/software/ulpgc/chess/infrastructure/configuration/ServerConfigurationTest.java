package software.ulpgc.chess.infrastructure.configuration;

import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ServerConfigurationTest {
    @Test
    void usesDefaultSettingsWithoutEnvironmentVariables() {
        ServerConfiguration configuration = ServerConfiguration.fromEnvironment(Map.of());

        assertEquals(8080, configuration.port());
        assertEquals(Path.of("data/match.db"), configuration.matchDatabaseFile());
        assertEquals("local", configuration.backendInstanceName());
    }

    @Test
    void readsSettingsFromEnvironmentVariables() {
        ServerConfiguration configuration = ServerConfiguration.fromEnvironment(Map.of(
                "CHESS_PORT", "9090", "CHESS_AUTH_DB_PATH", "custom/auth.db", "HOSTNAME", "replica-one"));

        assertEquals(9090, configuration.port());
        assertEquals(Path.of("custom/auth.db"), configuration.authDatabaseFile());
        assertEquals("replica-one", configuration.backendInstanceName());
    }
}
