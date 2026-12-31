package software.ulpgc.chess.infrastructure.adapters.out.sqlite;

import software.ulpgc.chess.architecture.model.PlayerProfile;
import software.ulpgc.chess.architecture.ports.out.PlayerProfileRepository;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

/** Stores public player profiles in SQLite. */
public final class SqlitePlayerProfileRepository implements PlayerProfileRepository {
    private final SqliteConnectionFactory connectionFactory;

    public SqlitePlayerProfileRepository(SqliteConnectionFactory connectionFactory) throws IOException {
        this.connectionFactory = connectionFactory;
        try {
            connectionFactory.createTable(PlayerProfileSqlStatements.CREATE_TABLE);
        } catch (SQLException exception) {
            throw new IOException("No se pudo inicializar la tabla de perfiles.", exception);
        }
    }

    @Override
    public void createProfile(String userId, String nickname) throws IOException {
        try (Connection connection = connectionFactory.openConnection();
             PreparedStatement insertStatement = connection.prepareStatement(PlayerProfileSqlStatements.INSERT)) {
            insertStatement.setString(1, userId);
            insertStatement.setString(2, nickname);
            insertStatement.executeUpdate();
        } catch (SQLException exception) {
            throw new IOException("No se pudo crear el perfil.", exception);
        }
    }

    @Override
    public Optional<PlayerProfile> findByUserId(String userId) throws IOException {
        try (Connection connection = connectionFactory.openConnection();
             PreparedStatement findStatement =
                     connection.prepareStatement(PlayerProfileSqlStatements.FIND_BY_USER_ID)) {
            findStatement.setString(1, userId);
            try (ResultSet profileRow = findStatement.executeQuery()) {
                return profileRow.next() ? Optional.of(readProfile(profileRow)) : Optional.empty();
            }
        } catch (SQLException exception) {
            throw new IOException("No se pudo consultar el perfil.", exception);
        }
    }

    private PlayerProfile readProfile(ResultSet profileRow) throws SQLException {
        return new PlayerProfile(
                profileRow.getString("user_id"),
                profileRow.getString("nickname"),
                profileRow.getInt("wins"),
                profileRow.getInt("losses"),
                profileRow.getInt("draws"));
    }
}
