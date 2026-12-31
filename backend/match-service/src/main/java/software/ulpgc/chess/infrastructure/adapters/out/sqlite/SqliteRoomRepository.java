package software.ulpgc.chess.infrastructure.adapters.out.sqlite;

import software.ulpgc.chess.architecture.domain.ChessGame;
import software.ulpgc.chess.architecture.model.StoredRoom;
import software.ulpgc.chess.architecture.ports.out.RoomRepository;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Stores room state in SQLite so all backend replicas see the same games. */
public final class SqliteRoomRepository implements RoomRepository {
    private final SqliteConnectionFactory connectionFactory;
    private final SqliteRoomMapper roomMapper = new SqliteRoomMapper();
    private final UnreadableRoomReporter unreadableRoomReporter = new UnreadableRoomReporter();

    public SqliteRoomRepository(SqliteConnectionFactory connectionFactory) throws IOException {
        this.connectionFactory = connectionFactory;
        try {
            new SqliteRoomSchemaInitializer(connectionFactory).initializeSchema();
        } catch (SQLException exception) {
            throw new IOException("No se pudo inicializar la base de datos de salas.", exception);
        }
    }

    @Override
    public Optional<StoredRoom> findByCode(String roomCode) throws IOException {
        try (Connection connection = connectionFactory.openConnection();
             PreparedStatement findStatement = connection.prepareStatement(RoomSqlStatements.FIND_BY_CODE)) {
            findStatement.setString(1, SqliteRoomMapper.normalizeRoomCode(roomCode));
            try (ResultSet roomRow = findStatement.executeQuery()) {
                return roomRow.next() ? Optional.of(roomMapper.readStoredRoom(roomRow)) : Optional.empty();
            }
        } catch (SQLException exception) {
            throw new IOException("No se pudo consultar la sala.", exception);
        }
    }

    @Override
    public List<StoredRoom> findAll() throws IOException {
        try (Connection connection = connectionFactory.openConnection();
             PreparedStatement findStatement = connection.prepareStatement(RoomSqlStatements.FIND_ALL);
             ResultSet roomRows = findStatement.executeQuery()) {
            List<StoredRoom> storedRooms = new ArrayList<>();
            while (roomRows.next()) {
                addReadableRoom(roomRows, storedRooms);
            }
            return storedRooms;
        } catch (SQLException exception) {
            throw new IOException("No se pudieron consultar las salas.", exception);
        }
    }

    /** One damaged game must not hide the others. */
    private void addReadableRoom(ResultSet roomRow, List<StoredRoom> storedRooms) throws SQLException {
        try {
            storedRooms.add(roomMapper.readStoredRoom(roomRow));
        } catch (UnreadableRoomException exception) {
            unreadableRoomReporter.reportOnce(exception);
        }
    }

    @Override
    public StoredRoom insert(ChessGame game) throws IOException {
        try (Connection connection = connectionFactory.openConnection();
             PreparedStatement insertStatement = connection.prepareStatement(RoomSqlStatements.INSERT)) {
            roomMapper.bindNewRoom(insertStatement, game);
            insertStatement.executeUpdate();
            return new StoredRoom(game, 0);
        } catch (SQLException exception) {
            throw new IOException("No se pudo crear la sala.", exception);
        }
    }

    @Override
    public StoredRoom update(ChessGame game, int expectedRevision) throws IOException {
        try (Connection connection = connectionFactory.openConnection();
             PreparedStatement updateStatement =
                     connection.prepareStatement(RoomSqlStatements.UPDATE_EXPECTED_REVISION)) {
            roomMapper.bindUpdatedRoom(updateStatement, game, expectedRevision);
            checkRoomWasUpdated(updateStatement.executeUpdate());
            return new StoredRoom(game, expectedRevision + 1);
        } catch (SQLException exception) {
            throw new IOException("No se pudo guardar el cambio de la sala.", exception);
        }
    }

    private void checkRoomWasUpdated(int updatedRowCount) {
        if (updatedRowCount != 1) {
            throw new IllegalStateException(
                    "La sala cambió en otro servidor. Actualiza la partida e inténtalo de nuevo.");
        }
    }
}
