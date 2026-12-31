package software.ulpgc.chess.infrastructure.adapters.out.sqlite;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/** Opens configured connections to one SQLite database file. */
public final class SqliteConnectionFactory {
    private static final String WAIT_FOR_LOCKED_DATABASE = "PRAGMA busy_timeout = 10000";
    private static final String ENABLE_WRITE_AHEAD_LOG = "PRAGMA journal_mode = WAL";
    private final String databaseUrl;

    public SqliteConnectionFactory(Path databaseFile) throws IOException {
        Path absoluteDatabaseFile = databaseFile.toAbsolutePath();
        Files.createDirectories(absoluteDatabaseFile.getParent());
        this.databaseUrl = "jdbc:sqlite:" + absoluteDatabaseFile;
    }

    Connection openConnection() throws SQLException {
        Connection connection = DriverManager.getConnection(databaseUrl);
        try (Statement statement = connection.createStatement()) {
            statement.execute(WAIT_FOR_LOCKED_DATABASE);
        }
        return connection;
    }

    void createTable(String createTableStatement) throws SQLException {
        try (Connection connection = openConnection(); Statement statement = connection.createStatement()) {
            statement.execute(ENABLE_WRITE_AHEAD_LOG);
            statement.execute(createTableStatement);
        }
    }
}
