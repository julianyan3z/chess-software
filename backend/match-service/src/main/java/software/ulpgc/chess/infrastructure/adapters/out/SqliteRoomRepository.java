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
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/** Stores room state in SQLite so all backend replicas see the same games. */
public final class SqliteRoomRepository implements RoomRepository {
    private final String databaseUrl;
    private final SqliteDialect dialect;

    public SqliteRoomRepository(Path databaseFile,SqliteDialect dialect) throws IOException {
        this.dialect=dialect;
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
                return resultSet.next() ? Optional.of(readRoom(resultSet)) : Optional.empty();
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
                rooms.add(readRoom(resultSet));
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
            bindGame(statement, game);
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
            statement.setString(1, game.white());
            statement.setString(2, game.black());
            statement.setString(3, game.createdAt().toString());
            statement.setString(4, String.join(",", game.moves()));
            statement.setInt(5,game.timeControlMinutes());
            statement.setInt(6,game.botGame()?1:0);
            statement.setLong(7,game.storedWhiteMillis()); statement.setLong(8,game.storedBlackMillis());
            statement.setString(9,game.clockStartedAt()==null?null:game.clockStartedAt().toString());
            statement.setString(10, game.code().toUpperCase(Locale.ROOT));
            statement.setInt(11, expectedRevision);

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

    private static void bindGame(PreparedStatement statement, ChessGame game) throws SQLException {
        statement.setString(1, game.code().toUpperCase(Locale.ROOT));
        statement.setString(2, game.id());
        statement.setString(3, game.white());
        statement.setString(4, game.black());
        statement.setString(5, game.createdAt().toString());
        statement.setString(6, String.join(",", game.moves()));
        statement.setInt(7,game.timeControlMinutes());
        statement.setInt(8,game.botGame()?1:0);
        statement.setLong(9,game.storedWhiteMillis()); statement.setLong(10,game.storedBlackMillis());
        statement.setString(11,game.clockStartedAt()==null?null:game.clockStartedAt().toString());
    }

    private static StoredRoom readRoom(ResultSet resultSet) throws SQLException {
        try {
            String blackPlayer = resultSet.getString("black_player");
            ChessGame game = new ChessGame(
                    resultSet.getString("game_id"),
                    resultSet.getString("room_code"),
                    resultSet.getString("white_player"),
                    null,
                    Instant.parse(resultSet.getString("created_at")),
                    resultSet.getInt("time_control_minutes"),resultSet.getInt("bot_game")!=0,
                    resultSet.getLong("white_millis"),resultSet.getLong("black_millis"),
                    resultSet.getString("clock_started_at")==null?null:Instant.parse(resultSet.getString("clock_started_at")));

            if (blackPlayer != null) {
                game.join(blackPlayer);
            }
            replaySavedMoves(game, resultSet.getString("moves"));
            return new StoredRoom(game, resultSet.getInt("revision"));
        } catch (RuntimeException exception) {
            throw new SQLException("La sala guardada contiene datos inválidos.", exception);
        }
    }

    private static void addColumnIfMissing(Connection connection,String name,String definition) throws SQLException {
        try(Statement statement=connection.createStatement();ResultSet columns=statement.executeQuery("PRAGMA table_info(chess_rooms)")) {
            while(columns.next()) if(columns.getString("name").equalsIgnoreCase(name)) return;
        }
        try(Statement statement=connection.createStatement()) { statement.execute("ALTER TABLE chess_rooms ADD COLUMN "+name+" "+definition); }
    }

    private static void replaySavedMoves(ChessGame game, String savedMoves) {
        if (savedMoves == null || savedMoves.isBlank()) {
            return;
        }
        for (String move : savedMoves.split(",")) {
            game.replay(move);
        }
    }

    private static IOException databaseError(String message, Exception cause) {
        return new IOException(message, cause);
    }
}
