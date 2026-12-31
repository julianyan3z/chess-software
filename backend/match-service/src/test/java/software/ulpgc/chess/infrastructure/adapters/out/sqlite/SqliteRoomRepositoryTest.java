package software.ulpgc.chess.infrastructure.adapters.out.sqlite;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import software.ulpgc.chess.architecture.domain.ChessGame;
import software.ulpgc.chess.architecture.model.StoredRoom;

import java.io.IOException;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SqliteRoomRepositoryTest {
    @TempDir
    private Path temporaryDirectory;
    private SqliteRoomRepository roomRepository;

    @BeforeEach
    void openRepository() throws IOException {
        roomRepository = createRepository();
    }

    @Test
    void keepsPlayersAndMovesAfterReopeningTheDatabase() throws IOException {
        StoredRoom newRoom = roomRepository.insert(createWaitingGame());
        ChessGame game = newRoom.game();
        game.join("second-player");
        game.move("room-creator", "e2", "e4");
        roomRepository.update(game, newRoom.revision());

        ChessGame reopenedGame = createRepository().findByCode("abc123").orElseThrow().game();

        assertEquals("second-player", reopenedGame.black());
        assertEquals(List.of("e2e4"), reopenedGame.moves());
        assertEquals("ACTIVE", reopenedGame.status());
        assertEquals(1, roomRepository.findAll().size());
    }

    @Test
    void rejectsUpdatesOverAnOutdatedRevision() throws IOException {
        StoredRoom storedRoom = roomRepository.insert(createWaitingGame());
        storedRoom.game().join("second-player");
        roomRepository.update(storedRoom.game(), storedRoom.revision());

        assertThrows(IllegalStateException.class,
                () -> roomRepository.update(storedRoom.game(), storedRoom.revision()));
    }

    @Test
    void returnsNothingForUnknownCodes() throws IOException {
        assertTrue(roomRepository.findByCode("ZZZZZZ").isEmpty());
    }

    @Test
    void damagedGameDoesNotHideTheOtherRooms() throws IOException, SQLException {
        roomRepository.insert(createWaitingGame());
        roomRepository.insert(new ChessGame("damaged-id", "DAMAGE", "room-creator", "second-player",
                Instant.now(), 5, false));
        saveIllegalMoveIn("DAMAGE");

        List<StoredRoom> storedRooms = roomRepository.findAll();

        assertEquals(List.of("ABC123"), storedRooms.stream().map(storedRoom -> storedRoom.game().code()).toList());
    }

    private void saveIllegalMoveIn(String roomCode) throws IOException, SQLException {
        SqliteConnectionFactory connectionFactory =
                new SqliteConnectionFactory(temporaryDirectory.resolve("match.db"));
        try (Connection connection = connectionFactory.openConnection();
             PreparedStatement updateStatement = connection.prepareStatement(
                     "UPDATE chess_rooms SET moves = 'e2e5' WHERE room_code = ?")) {
            updateStatement.setString(1, roomCode);
            assertEquals(1, updateStatement.executeUpdate());
        }
    }

    private SqliteRoomRepository createRepository() throws IOException {
        return new SqliteRoomRepository(new SqliteConnectionFactory(temporaryDirectory.resolve("match.db")));
    }

    private static ChessGame createWaitingGame() {
        return new ChessGame("game-id", "ABC123", "room-creator", null, Instant.now(), 5, false);
    }
}
