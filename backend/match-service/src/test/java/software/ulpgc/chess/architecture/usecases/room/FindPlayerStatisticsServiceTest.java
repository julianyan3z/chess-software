package software.ulpgc.chess.architecture.usecases.room;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.domain.ChessGame;
import software.ulpgc.chess.architecture.model.PlayerStatistics;

import java.io.IOException;
import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class FindPlayerStatisticsServiceTest {
    private static final String PLAYER = "first-player";
    private static final String OPPONENT = "second-player";
    private static final long FIVE_MINUTES_IN_MILLIS = 300_000;
    private static final List<String> BLACK_CHECKMATE_MOVES = List.of("f2f3", "e7e5", "g2g4", "d8h4");
    private static final List<String> STALEMATE_MOVES = List.of(
            "e2e3", "a7a5", "d1h5", "a8a6", "h5a5", "h7h5", "h2h4", "a6h6", "a5c7", "f7f6",
            "c7d7", "e8f7", "d7b7", "d8d3", "b7b8", "d3h7", "b8c8", "f7g6", "c8e6");

    private final InMemoryRoomRepository roomRepository = new InMemoryRoomRepository();
    private final FindPlayerStatisticsService findPlayerStatisticsService =
            new FindPlayerStatisticsService(roomRepository);

    @Test
    void countsWinsLossesAndDrawsOfBothPlayers() throws IOException {
        storeGame("MATE01", PLAYER, OPPONENT, FIVE_MINUTES_IN_MILLIS, BLACK_CHECKMATE_MOVES);
        storeGame("MATE02", OPPONENT, PLAYER, FIVE_MINUTES_IN_MILLIS, BLACK_CHECKMATE_MOVES);
        storeGame("DRAW01", PLAYER, OPPONENT, FIVE_MINUTES_IN_MILLIS, STALEMATE_MOVES);

        assertEquals(new PlayerStatistics(1, 1, 1), findPlayerStatisticsService.findPlayerStatistics(PLAYER));
        assertEquals(new PlayerStatistics(1, 1, 1),
                findPlayerStatisticsService.findPlayerStatistics(OPPONENT.toUpperCase()));
    }

    @Test
    void countsGamesFinishedByTimeout() throws IOException {
        storeGame("TIME01", PLAYER, OPPONENT, 0, List.of());

        assertEquals(new PlayerStatistics(0, 1, 0), findPlayerStatisticsService.findPlayerStatistics(PLAYER));
        assertEquals(new PlayerStatistics(1, 0, 0), findPlayerStatisticsService.findPlayerStatistics(OPPONENT));
    }

    @Test
    void ignoresUnfinishedGamesAndGamesOfOtherPlayers() throws IOException {
        storeGame("PLAY01", PLAYER, OPPONENT, FIVE_MINUTES_IN_MILLIS, List.of("e2e4"));
        storeGame("WAIT01", PLAYER, null, FIVE_MINUTES_IN_MILLIS, List.of());
        storeGame("MATE03", "third-player", OPPONENT, FIVE_MINUTES_IN_MILLIS, BLACK_CHECKMATE_MOVES);

        assertEquals(new PlayerStatistics(0, 0, 0), findPlayerStatisticsService.findPlayerStatistics(PLAYER));
    }

    private void storeGame(String roomCode, String whitePlayer, String blackPlayer, long whiteMillis,
                           List<String> savedMoves) {
        Instant now = Instant.now();
        ChessGame game = new ChessGame("game-" + roomCode, roomCode, whitePlayer, blackPlayer, now,
                5, false, whiteMillis, FIVE_MINUTES_IN_MILLIS, now);
        savedMoves.forEach(game::replay);
        roomRepository.insert(game);
    }
}
