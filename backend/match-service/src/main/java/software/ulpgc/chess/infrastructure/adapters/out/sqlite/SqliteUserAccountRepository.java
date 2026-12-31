package software.ulpgc.chess.infrastructure.adapters.out.sqlite;

import software.ulpgc.chess.architecture.model.HashedPassword;
import software.ulpgc.chess.architecture.model.UserAccount;
import software.ulpgc.chess.architecture.ports.out.UserAccountRepository;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

/** Stores account credentials in SQLite. */
public final class SqliteUserAccountRepository implements UserAccountRepository {
    private final SqliteConnectionFactory connectionFactory;

    public SqliteUserAccountRepository(SqliteConnectionFactory connectionFactory) throws IOException {
        this.connectionFactory = connectionFactory;
        try {
            connectionFactory.createTable(UserAccountSqlStatements.CREATE_TABLE);
        } catch (SQLException exception) {
            throw new IOException("No se pudo inicializar la tabla de usuarios.", exception);
        }
    }

    @Override
    public Optional<UserAccount> findByUsername(String username) throws IOException {
        return findAccount(UserAccountSqlStatements.FIND_BY_USERNAME, username);
    }

    @Override
    public Optional<UserAccount> findByUserId(String userId) throws IOException {
        return findAccount(UserAccountSqlStatements.FIND_BY_USER_ID, userId);
    }

    @Override
    public void save(UserAccount userAccount) throws IOException {
        try (Connection connection = connectionFactory.openConnection();
             PreparedStatement insertStatement = connection.prepareStatement(UserAccountSqlStatements.INSERT)) {
            insertStatement.setString(1, userAccount.userId());
            insertStatement.setString(2, userAccount.username());
            insertStatement.setString(3, userAccount.hashedPassword().salt());
            insertStatement.setString(4, userAccount.hashedPassword().hash());
            insertStatement.executeUpdate();
        } catch (SQLException exception) {
            throw new IOException("No se pudo registrar el usuario.", exception);
        }
    }

    private Optional<UserAccount> findAccount(String findAccountSql, String searchedValue) throws IOException {
        try (Connection connection = connectionFactory.openConnection();
             PreparedStatement findStatement = connection.prepareStatement(findAccountSql)) {
            findStatement.setString(1, searchedValue);
            try (ResultSet accountRow = findStatement.executeQuery()) {
                return accountRow.next() ? Optional.of(readAccount(accountRow)) : Optional.empty();
            }
        } catch (SQLException exception) {
            throw new IOException("No se pudo consultar el usuario.", exception);
        }
    }

    private UserAccount readAccount(ResultSet accountRow) throws SQLException {
        HashedPassword hashedPassword = new HashedPassword(
                accountRow.getString("password_salt"), accountRow.getString("password_hash"));
        return new UserAccount(accountRow.getString("user_id"), accountRow.getString("username"), hashedPassword);
    }
}
