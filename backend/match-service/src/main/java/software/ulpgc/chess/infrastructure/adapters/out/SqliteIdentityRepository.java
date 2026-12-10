package software.ulpgc.chess.infrastructure.adapters.out;

import software.ulpgc.chess.architecture.model.PlayerProfile;
import software.ulpgc.chess.architecture.model.UserAccount;
import software.ulpgc.chess.architecture.ports.out.AuthRepository;
import software.ulpgc.chess.architecture.ports.out.PlayerRepository;
import software.ulpgc.chess.infrastructure.dialect.SqliteDialect;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.*;
import java.time.Instant;
import java.util.Optional;

/** Keeps authentication credentials and public player statistics in separate SQLite files. */
public final class SqliteIdentityRepository implements AuthRepository, PlayerRepository {
    private final String authUrl;
    private final String playerUrl;
    private final SqliteDialect dialect;

    public SqliteIdentityRepository(Path authFile, Path playerFile,SqliteDialect dialect) throws IOException {
        this.dialect=dialect;
        createParent(authFile);
        createParent(playerFile);
        authUrl = "jdbc:sqlite:" + authFile.toAbsolutePath();
        playerUrl = "jdbc:sqlite:" + playerFile.toAbsolutePath();
        initializeAuthDatabase();
        initializePlayerDatabase();
    }

    @Override public Optional<UserAccount> findUserByUsername(String username) throws IOException {
        try (Connection c = auth(); PreparedStatement s = c.prepareStatement(dialect.findUserByUsername())) {
            s.setString(1, username);
            try (ResultSet r = s.executeQuery()) {
                return r.next() ? Optional.of(new UserAccount(r.getString(1), r.getString(2), r.getString(3), r.getString(4))) : Optional.empty();
            }
        } catch (SQLException e) { throw io("No se pudo consultar el usuario.", e); }
    }

    @Override public Optional<UserAccount> findUserById(String id) throws IOException {
        try (Connection c = auth(); PreparedStatement s = c.prepareStatement(dialect.findUserById())) {
            s.setString(1, id);
            try (ResultSet r = s.executeQuery()) {
                return r.next() ? Optional.of(new UserAccount(r.getString(1), r.getString(2), r.getString(3), r.getString(4))) : Optional.empty();
            }
        } catch (SQLException e) { throw io("No se pudo consultar el usuario.", e); }
    }

    @Override public boolean usernameExists(String username) throws IOException {
        return findUserByUsername(username).isPresent();
    }

    @Override public void saveUser(UserAccount user) throws IOException {
        try (Connection c = auth(); PreparedStatement s = c.prepareStatement(dialect.insertUser())) {
            s.setString(1, user.id()); s.setString(2, user.username()); s.setString(3, user.passwordSalt()); s.setString(4, user.passwordHash()); s.executeUpdate();
        } catch (SQLException e) { throw io("No se pudo registrar el usuario.", e); }
    }

    @Override public void saveSession(String hash, String userId, Instant expiresAt) throws IOException {
        try (Connection c = auth(); PreparedStatement s = c.prepareStatement(dialect.saveSession())) {
            s.setString(1, hash); s.setString(2, userId); s.setString(3, expiresAt.toString()); s.executeUpdate();
        } catch (SQLException e) { throw io("No se pudo guardar la sesión.", e); }
    }

    @Override public Optional<String> findUserIdBySession(String hash, Instant now) throws IOException {
        try (Connection c = auth(); PreparedStatement s = c.prepareStatement(dialect.findSessionUser())) {
            s.setString(1, hash); s.setString(2, now.toString());
            try (ResultSet r = s.executeQuery()) { return r.next() ? Optional.of(r.getString(1)) : Optional.empty(); }
        } catch (SQLException e) { throw io("No se pudo validar la sesión.", e); }
    }

    @Override public void deleteSession(String hash) throws IOException {
        try (Connection c = auth(); PreparedStatement s = c.prepareStatement(dialect.deleteSession())) {
            s.setString(1, hash); s.executeUpdate();
        } catch (SQLException e) { throw io("No se pudo cerrar la sesión.", e); }
    }

    @Override public void createProfile(String userId, String nickname) throws IOException {
        try (Connection c = players(); PreparedStatement s = c.prepareStatement(dialect.insertPlayerProfile())) {
            s.setString(1, userId); s.setString(2, nickname); s.executeUpdate();
        } catch (SQLException e) { throw io("No se pudo crear el perfil.", e); }
    }

    @Override public Optional<PlayerProfile> findByUserId(String userId) throws IOException {
        try (Connection c = players(); PreparedStatement s = c.prepareStatement(dialect.findPlayerProfile())) {
            s.setString(1, userId);
            try (ResultSet r = s.executeQuery()) {
                return r.next() ? Optional.of(new PlayerProfile(r.getString(1),r.getString(2),r.getInt(3),r.getInt(4),r.getInt(5))) : Optional.empty();
            }
        } catch (SQLException e) { throw io("No se pudo consultar el perfil.", e); }
    }

    private void initializeAuthDatabase() throws IOException {
        try (Connection c=auth(); Statement s=c.createStatement()) {
            s.execute("PRAGMA journal_mode=WAL");
            s.execute(dialect.createUsersTable());
            s.execute(dialect.createSessionsTable());
        } catch(SQLException e) { throw io("No se pudo inicializar auth.db.",e); }
    }
    private void initializePlayerDatabase() throws IOException {
        try(Connection c=players(); Statement s=c.createStatement()) {
            s.execute("PRAGMA journal_mode=WAL");
            s.execute(dialect.createPlayerProfilesTable());
        } catch(SQLException e) { throw io("No se pudo inicializar player.db.",e); }
    }
    private Connection auth() throws SQLException { return connect(authUrl); }
    private Connection players() throws SQLException { return connect(playerUrl); }
    private static Connection connect(String url) throws SQLException { Connection c=DriverManager.getConnection(url); try(Statement s=c.createStatement()){s.execute("PRAGMA busy_timeout=10000");} return c; }
    private static void createParent(Path file) throws IOException { if(file.toAbsolutePath().getParent()!=null) Files.createDirectories(file.toAbsolutePath().getParent()); }
    private static IOException io(String message, Exception cause) { return new IOException(message,cause); }
}
