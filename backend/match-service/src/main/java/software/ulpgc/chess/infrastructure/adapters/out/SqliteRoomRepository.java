package software.ulpgc.chess.infrastructure.adapters.out;

import software.ulpgc.chess.architecture.domain.ChessGame;
import software.ulpgc.chess.architecture.model.StoredRoom;
import software.ulpgc.chess.architecture.ports.out.RoomRepository;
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
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/** Stores room state in SQLite so all backend replicas see the same games. */
public final class SqliteRoomRepository implements RoomRepository {
    private final String databaseUrl;
    private final SqliteDialect dialect;
    private final SqliteRoomMapper roomMapper = new SqliteRoomMapper();

    public SqliteRoomRepository(Path databaseFile, SqliteDialect dialect) throws IOException {
        this.dialect = dialect;
        createDatabaseDirectory(databaseFile);
        this.databaseUrl = "jdbc:sqlite:" + databaseFile.toAbsolutePath();
        initializeDatabase();
    }

    @Override
    public Optional<StoredRoom> findByCode(String roomCode) throws IOException {
        String sql = dialect.findRoomByCode();
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, roomCode.toUpperCase(Locale.ROOT));
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? Optional.of(roomMapper.readStoredRoom(resultSet)) : Optional.empty();
            }
        } catch (SQLException | RuntimeException exception) {
            throw databaseError("No se pudo consultar la sala.", exception);
        }
    }

    @Override
    public List<StoredRoom> findAll() throws IOException {
        String sql = dialect.findAllRooms();
        try (Connection connection = openConnection();
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(sql)) {
            List<StoredRoom> rooms = new ArrayList<>();
            while (resultSet.next()) {
                rooms.add(roomMapper.readStoredRoom(resultSet));
            }
            return rooms;
        } catch (SQLException | RuntimeException exception) {
            throw databaseError("No se pudieron consultar las salas.", exception);
        }
    }

    @Override
    public StoredRoom insert(ChessGame game) throws IOException {
        String sql = dialect.insertRoom();
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            roomMapper.bindNewRoom(statement, game);
            statement.executeUpdate();
            return new StoredRoom(game, 0);
        } catch (SQLException exception) {
            throw databaseError("No se pudo crear la sala.", exception);
        }
    }

    @Override
    public StoredRoom update(ChessGame game, int expectedRevision) throws IOException {
        String sql = dialect.updateRoom();
        try (Connection connection = openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            roomMapper.bindUpdatedRoom(statement, game, expectedRevision);

            if (statement.executeUpdate() != 1) {
                throw new IllegalStateException(
                        "La sala cambió en otro servidor. Actualiza la partida e inténtalo de nuevo.");
            }
            return new StoredRoom(game, expectedRevision + 1);
        } catch (SQLException exception) {
            throw databaseError("No se pudo guardar el cambio de la sala.", exception);
        }
    }

    private void initializeDatabase() throws IOException {
        try (Connection connection = openConnection();
             Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA journal_mode = WAL");
            statement.execute(dialect.createRoomsTable());
            addColumnIfMissing(connection, "time_control_minutes", "INTEGER NOT NULL DEFAULT 10");
            addColumnIfMissing(connection, "bot_game", "INTEGER NOT NULL DEFAULT 0");
            addColumnIfMissing(connection, "white_millis", "INTEGER NOT NULL DEFAULT 600000");
            addColumnIfMissing(connection, "black_millis", "INTEGER NOT NULL DEFAULT 600000");
            addColumnIfMissing(connection, "clock_started_at", "TEXT");
        } catch (SQLException exception) {
            throw databaseError("No se pudo inicializar la base de datos SQLite.", exception);
        }
    }

    private Connection openConnection() throws SQLException {
        Connection connection = DriverManager.getConnection(databaseUrl);
        try (Statement statement = connection.createStatement()) {
            statement.execute("PRAGMA busy_timeout = 10000");
        }
        return connection;
    }

    private static void createDatabaseDirectory(Path databaseFile) throws IOException {
        Path parent = databaseFile.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
    }

    private static void addColumnIfMissing(Connection connection, String name, String definition) throws SQLException {
        try (Statement statement = connection.createStatement();
             ResultSet columns = statement.executeQuery("PRAGMA table_info(chess_rooms)")) {
            while (columns.next()) {
                if (columns.getString("name").equalsIgnoreCase(name)) {
                    return;
                }
            }
        }
        try (Statement statement = connection.createStatement()) {
            statement.execute("ALTER TABLE chess_rooms ADD COLUMN " + name + " " + definition);
        }
    }

    private static IOException databaseError(String message, Exception cause) {
        return new IOException(message, cause);
    }
}
