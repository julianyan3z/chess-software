package software.ulpgc.chess.infrastructure.adapters.out;

import software.ulpgc.chess.architecture.model.PlayerProfile;
import software.ulpgc.chess.architecture.model.UserAccount;
import software.ulpgc.chess.architecture.ports.out.AuthRepository;
import software.ulpgc.chess.architecture.ports.out.PlayerRepository;
import software.ulpgc.chess.infrastructure.dialect.SqliteDialect;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.Instant;
import java.util.Optional;

/** Keeps authentication credentials and public player statistics in separate SQLite files. */
public final class SqliteIdentityRepository implements AuthRepository, PlayerRepository {
    private final String authDatabaseUrl;
    private final String playerDatabaseUrl;
    private final SqliteDialect dialect;

    public SqliteIdentityRepository(Path authDatabaseFile, Path playerDatabaseFile, SqliteDialect dialect)
            throws IOException {
        this.dialect = dialect;
        createDatabaseDirectory(authDatabaseFile);
        createDatabaseDirectory(playerDatabaseFile);
        authDatabaseUrl = "jdbc:sqlite:" + authDatabaseFile.toAbsolutePath();
        playerDatabaseUrl = "jdbc:sqlite:" + playerDatabaseFile.toAbsolutePath();
        initializeAuthDatabase();
        initializePlayerDatabase();
    }

    @Override
    public Optional<UserAccount> findUserByUsername(String username) throws IOException {
        return findUserAccount(dialect.findUserByUsername(), username);
    }

    @Override
    public Optional<UserAccount> findUserById(String userId) throws IOException {
        return findUserAccount(dialect.findUserById(), userId);
    }

    @Override
    public boolean usernameExists(String username) throws IOException {
        return findUserByUsername(username).isPresent();
    }

    @Override
    public void saveUser(UserAccount userAccount) throws IOException {
        try (Connection connection = openAuthConnection();
             PreparedStatement insertStatement = connection.prepareStatement(dialect.insertUser())) {
            insertStatement.setString(1, userAccount.id());
            insertStatement.setString(2, userAccount.username());
            insertStatement.setString(3, userAccount.passwordSalt());
            insertStatement.setString(4, userAccount.passwordHash());
            insertStatement.executeUpdate();
        } catch (SQLException exception) {
            throw databaseError("No se pudo registrar el usuario.", exception);
        }
    }

    @Override
    public void saveSession(String tokenHash, String userId, Instant expiresAt) throws IOException {
        try (Connection connection = openAuthConnection();
             PreparedStatement saveStatement = connection.prepareStatement(dialect.saveSession())) {
            saveStatement.setString(1, tokenHash);
            saveStatement.setString(2, userId);
            saveStatement.setString(3, expiresAt.toString());
            saveStatement.executeUpdate();
        } catch (SQLException exception) {
            throw databaseError("No se pudo guardar la sesión.", exception);
        }
    }

    @Override
    public Optional<String> findUserIdBySession(String tokenHash, Instant currentInstant) throws IOException {
        try (Connection connection = openAuthConnection();
             PreparedStatement findStatement = connection.prepareStatement(dialect.findSessionUser())) {
            findStatement.setString(1, tokenHash);
            findStatement.setString(2, currentInstant.toString());
            try (ResultSet sessionRow = findStatement.executeQuery()) {
                return sessionRow.next() ? Optional.of(sessionRow.getString("user_id")) : Optional.empty();
            }
        } catch (SQLException exception) {
            throw databaseError("No se pudo validar la sesión.", exception);
        }
    }

    @Override
    public void deleteSession(String tokenHash) throws IOException {
        try (Connection connection = openAuthConnection();
             PreparedStatement deleteStatement = connection.prepareStatement(dialect.deleteSession())) {
            deleteStatement.setString(1, tokenHash);
            deleteStatement.executeUpdate();
        } catch (SQLException exception) {
            throw databaseError("No se pudo cerrar la sesión.", exception);
        }
    }

    @Override
    public void createProfile(String userId, String nickname) throws IOException {
        try (Connection connection = openPlayerConnection();
             PreparedStatement insertStatement = connection.prepareStatement(dialect.insertPlayerProfile())) {
            insertStatement.setString(1, userId);
            insertStatement.setString(2, nickname);
            insertStatement.executeUpdate();
        } catch (SQLException exception) {
            throw databaseError("No se pudo crear el perfil.", exception);
        }
    }

    @Override
    public Optional<PlayerProfile> findByUserId(String userId) throws IOException {
        try (Connection connection = openPlayerConnection();
             PreparedStatement findStatement = connection.prepareStatement(dialect.findPlayerProfile())) {
            findStatement.setString(1, userId);
            try (ResultSet profileRow = findStatement.executeQuery()) {
                return profileRow.next() ? Optional.of(readPlayerProfile(profileRow)) : Optional.empty();
            }
        } catch (SQLException exception) {
            throw databaseError("No se pudo consultar el perfil.", exception);
        }
    }

    private Optional<UserAccount> findUserAccount(String findUserSql, String searchedValue) throws IOException {
        try (Connection connection = openAuthConnection();
             PreparedStatement findStatement = connection.prepareStatement(findUserSql)) {
            findStatement.setString(1, searchedValue);
            try (ResultSet userRow = findStatement.executeQuery()) {
                return userRow.next() ? Optional.of(readUserAccount(userRow)) : Optional.empty();
            }
        } catch (SQLException exception) {
            throw databaseError("No se pudo consultar el usuario.", exception);
        }
    }

    private static UserAccount readUserAccount(ResultSet userRow) throws SQLException {
        return new UserAccount(
                userRow.getString("user_id"),
                userRow.getString("username"),
                userRow.getString("password_salt"),
                userRow.getString("password_hash"));
    }

    private static PlayerProfile readPlayerProfile(ResultSet profileRow) throws SQLException {
        return new PlayerProfile(
                profileRow.getString("user_id"),
                profileRow.getString("nickname"),
                profileRow.getInt("wins"),
                profileRow.getInt("losses"),
                profileRow.getInt("draws"));
    }

    private void initializeAuthDatabase() throws IOException {
        try (Connection connection = openAuthConnection();
             Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA journal_mode=WAL");
            statement.execute(dialect.createUsersTable());
            statement.execute(dialect.createSessionsTable());
        } catch (SQLException exception) {
            throw databaseError("No se pudo inicializar auth.db.", exception);
        }
    }

    private void initializePlayerDatabase() throws IOException {
        try (Connection connection = openPlayerConnection();
             Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA journal_mode=WAL");
            statement.execute(dialect.createPlayerProfilesTable());
        } catch (SQLException exception) {
            throw databaseError("No se pudo inicializar player.db.", exception);
        }
    }

    private Connection openAuthConnection() throws SQLException {
        return openConnection(authDatabaseUrl);
    }

    private Connection openPlayerConnection() throws SQLException {
        return openConnection(playerDatabaseUrl);
    }

    private static Connection openConnection(String databaseUrl) throws SQLException {
        Connection connection = DriverManager.getConnection(databaseUrl);
        try (Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA busy_timeout=10000");
        }
        return connection;
    }

    private static void createDatabaseDirectory(Path databaseFile) throws IOException {
        Path parentDirectory = databaseFile.toAbsolutePath().getParent();
        if (parentDirectory != null) {
            Files.createDirectories(parentDirectory);
        }
    }

    private static IOException databaseError(String message, Exception cause) {
        return new IOException(message, cause);
    }
}
