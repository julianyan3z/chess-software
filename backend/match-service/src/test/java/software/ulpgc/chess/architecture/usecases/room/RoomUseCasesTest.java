package software.ulpgc.chess.architecture.usecases.room;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.domain.ChessGame;
import software.ulpgc.chess.architecture.domain.PromotionPiece;

import java.io.IOException;
import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RoomUseCasesTest {
    private static final String CREATOR = "room-creator";
    private static final String OPPONENT = "second-player";
    private static final int FIVE_MINUTES = 5;

    private int botDelayCount;
    private final InMemoryRoomRepository roomRepository = new InMemoryRoomRepository();
    private final CreateRoomService createRoomService = new CreateRoomService(roomRepository);
    private final JoinRoomService joinRoomService = new JoinRoomService(roomRepository);
    private final PlayMoveService playMoveService =
            new PlayMoveService(roomRepository, new BotTurnPlayer(() -> botDelayCount++));
    private final FindRoomByCodeService findRoomByCodeService = new FindRoomByCodeService(roomRepository);
    private final FindMatchByIdService findMatchByIdService = new FindMatchByIdService(roomRepository);
    private final ListRoomsService listRoomsService = new ListRoomsService(roomRepository);

    @Test
    void newRoomWaitsForAnOpponent() throws IOException {
        ChessGame game = createRoomService.createRoom(CREATOR, FIVE_MINUTES, false);

        assertEquals("WAITING", game.status());
        assertEquals(CREATOR, game.white());
        assertEquals(List.of(game), listRoomsService.listRooms());
    }

    @Test
    void twoPlayersJoinTheSameRoomAndRegisterMoves() throws IOException {
        String roomCode = createRoomService.createRoom(CREATOR, FIVE_MINUTES, false).code();
        joinRoomService.joinRoom(roomCode.toLowerCase(), OPPONENT);
        playMoveService.playMove(roomCode, CREATOR, "e2", "e4", PromotionPiece.QUEEN);
        playMoveService.playMove(roomCode, OPPONENT, "e7", "e5", PromotionPiece.QUEEN);

        ChessGame game = findRoomByCodeService.findRoomByCode(roomCode);

        assertEquals("ACTIVE", game.status());
        assertEquals(List.of("e2e4", "e7e5"), game.moves());
        assertEquals(0, botDelayCount);
    }

    @Test
    void botAnswersEveryPlayerMove() throws IOException {
        String roomCode = createRoomService.createRoom(CREATOR, FIVE_MINUTES, true).code();

        ChessGame game = playMoveService.playMove(roomCode, CREATOR, "e2", "e4", PromotionPiece.QUEEN);

        assertEquals(2, game.moves().size());
        assertEquals(1, botDelayCount);
    }

    @Test
    void illegalMoveIsNotRegistered() throws IOException {
        String roomCode = createRoomService.createRoom(CREATOR, FIVE_MINUTES, false).code();
        joinRoomService.joinRoom(roomCode, OPPONENT);

        assertThrows(IllegalArgumentException.class,
                () -> playMoveService.playMove(roomCode, CREATOR, "e2", "e5", PromotionPiece.QUEEN));
        assertEquals(List.of(), findRoomByCodeService.findRoomByCode(roomCode).moves());
    }

    @Test
    void fullRoomRejectsAnotherPlayer() throws IOException {
        String roomCode = createRoomService.createRoom(CREATOR, FIVE_MINUTES, false).code();
        joinRoomService.joinRoom(roomCode, OPPONENT);

        assertThrows(IllegalStateException.class, () -> joinRoomService.joinRoom(roomCode, "third-player"));
    }

    @Test
    void rejectsUnavailableTimeControlsAndEmptyNames() {
        assertThrows(IllegalArgumentException.class, () -> createRoomService.createRoom(CREATOR, 7, false));
        assertThrows(IllegalArgumentException.class, () -> createRoomService.createRoom(" ", FIVE_MINUTES, false));
    }

    @Test
    void findsRegisteredMatchesAndReportsMissingOnes() throws IOException {
        ChessGame game = createRoomService.createRoom(CREATOR, FIVE_MINUTES, false);

        assertSame(game, findMatchByIdService.findMatchById(game.id()));
        assertThrows(NoSuchElementException.class, () -> findMatchByIdService.findMatchById("missing-match"));
        assertThrows(NoSuchElementException.class, () -> findRoomByCodeService.findRoomByCode("ZZZZZZ"));
    }
}
