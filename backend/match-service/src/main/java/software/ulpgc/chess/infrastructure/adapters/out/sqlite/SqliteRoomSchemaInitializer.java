package software.ulpgc.chess.infrastructure.adapters.out.sqlite;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/** Creates the rooms table and adds the columns missing in older databases. */
final class SqliteRoomSchemaInitializer {
    private final SqliteConnectionFactory connectionFactory;

    SqliteRoomSchemaInitializer(SqliteConnectionFactory connectionFactory) {
        this.connectionFactory = connectionFactory;
    }

    void initializeSchema() throws SQLException {
        connectionFactory.createTable(RoomSqlStatements.CREATE_TABLE);
        try (Connection connection = connectionFactory.openConnection()) {
            addColumnIfMissing(connection, "time_control_minutes", "INTEGER NOT NULL DEFAULT 10");
            addColumnIfMissing(connection, "bot_game", "INTEGER NOT NULL DEFAULT 0");
            addColumnIfMissing(connection, "white_millis", "INTEGER NOT NULL DEFAULT 600000");
            addColumnIfMissing(connection, "black_millis", "INTEGER NOT NULL DEFAULT 600000");
            addColumnIfMissing(connection, "clock_started_at", "TEXT");
        }
    }

    private void addColumnIfMissing(Connection connection, String columnName, String columnDefinition)
            throws SQLException {
        if (columnExists(connection, columnName)) {
            return;
        }
        try (Statement statement = connection.createStatement()) {
            statement.execute("ALTER TABLE chess_rooms ADD COLUMN " + columnName + " " + columnDefinition);
        }
    }

    private boolean columnExists(Connection connection, String columnName) throws SQLException {
        try (Statement statement = connection.createStatement();
             ResultSet existingColumns = statement.executeQuery("PRAGMA table_info(chess_rooms)")) {
            while (existingColumns.next()) {
                if (existingColumns.getString("name").equalsIgnoreCase(columnName)) {
                    return true;
                }
            }
            return false;
        }
    }
}
