package software.ulpgc.chess.infrastructure.configuration;

import java.nio.file.Path;
import java.util.Map;

/** Network and database settings of one backend instance. */
public record ServerConfiguration(int port, Path matchDatabaseFile, Path authDatabaseFile,
                                  Path playerDatabaseFile, String backendInstanceName) {
    /** Reads the environment. The port and the match database can also be set as system properties. */
    public static ServerConfiguration fromEnvironment(Map<String, String> environmentVariables) {
        String port = environmentVariables.getOrDefault("CHESS_PORT", "8080");
        String matchDatabase = environmentVariables.getOrDefault("CHESS_DB_PATH", "data/match.db");
        return new ServerConfiguration(
                Integer.parseInt(System.getProperty("chess.port", port)),
                Path.of(System.getProperty("chess.database", matchDatabase)),
                Path.of(environmentVariables.getOrDefault("CHESS_AUTH_DB_PATH", "data/auth.db")),
                Path.of(environmentVariables.getOrDefault("CHESS_PLAYER_DB_PATH", "data/player.db")),
                environmentVariables.getOrDefault("HOSTNAME", "local"));
    }
}
