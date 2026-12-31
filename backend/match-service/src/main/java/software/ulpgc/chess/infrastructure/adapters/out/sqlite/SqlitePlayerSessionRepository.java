package software.ulpgc.chess.infrastructure.adapters.out.sqlite;

import software.ulpgc.chess.architecture.ports.out.PlayerSessionRepository;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.util.Optional;

/** Stores login sessions in SQLite. */
public final class SqlitePlayerSessionRepository implements PlayerSessionRepository {
    private final SqliteConnectionFactory connectionFactory;

    public SqlitePlayerSessionRepository(SqliteConnectionFactory connectionFactory) throws IOException {
        this.connectionFactory = connectionFactory;
        try {
            connectionFactory.createTable(PlayerSessionSqlStatements.CREATE_TABLE);
        } catch (SQLException exception) {
            throw new IOException("No se pudo inicializar la tabla de sesiones.", exception);
        }
    }

    @Override
    public void saveSession(String sessionTokenHash, String userId, Instant expiresAt) throws IOException {
        try (Connection connection = connectionFactory.openConnection();
             PreparedStatement saveStatement = connection.prepareStatement(PlayerSessionSqlStatements.SAVE)) {
            saveStatement.setString(1, sessionTokenHash);
            saveStatement.setString(2, userId);
            saveStatement.setString(3, expiresAt.toString());
            saveStatement.executeUpdate();
        } catch (SQLException exception) {
            throw new IOException("No se pudo guardar la sesión.", exception);
        }
    }

    @Override
    public Optional<String> findUserIdOfActiveSession(String sessionTokenHash, Instant currentInstant)
            throws IOException {
        try (Connection connection = connectionFactory.openConnection();
             PreparedStatement findStatement =
                     connection.prepareStatement(PlayerSessionSqlStatements.FIND_ACTIVE_SESSION_USER)) {
            findStatement.setString(1, sessionTokenHash);
            findStatement.setString(2, currentInstant.toString());
            try (ResultSet sessionRow = findStatement.executeQuery()) {
                return sessionRow.next() ? Optional.of(sessionRow.getString("user_id")) : Optional.empty();
            }
        } catch (SQLException exception) {
            throw new IOException("No se pudo validar la sesión.", exception);
        }
    }
}
