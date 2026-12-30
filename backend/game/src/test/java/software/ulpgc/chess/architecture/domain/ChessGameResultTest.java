package software.ulpgc.chess.architecture.domain;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class ChessGameResultTest {
    private static final String WHITE_PLAYER = "white-player";
    private static final String BLACK_PLAYER = "black-player";
    private static final long FIVE_MINUTES_IN_MILLIS = 300_000;

    @Test
    void blackWinsWhenWhiteRunsOutOfTime() {
        ChessGame game = createGameWithRemainingTime(0, FIVE_MINUTES_IN_MILLIS);

        assertEquals("TIMEOUT", game.finishReason());
        assertEquals(BLACK_PLAYER, game.winner());
        assertEquals("Se agotó el tiempo: gana black-player.", game.finishMessage());
    }

    @Test
    void whiteWinsWhenBlackRunsOutOfTime() {
        ChessGame game = createGameWithRemainingTime(FIVE_MINUTES_IN_MILLIS, 0);
        game.replay("e2e4");

        assertEquals(WHITE_PLAYER, game.winner());
    }

    @Test
    void playerWhoGivesCheckmateWins() {
        ChessGame game = createGameWithRemainingTime(FIVE_MINUTES_IN_MILLIS, FIVE_MINUTES_IN_MILLIS);
        game.move(WHITE_PLAYER, "f2", "f3");
        game.move(BLACK_PLAYER, "e7", "e5");
        game.move(WHITE_PLAYER, "g2", "g4");
        game.move(BLACK_PLAYER, "d8", "h4");

        assertEquals("CHECKMATE", game.finishReason());
        assertEquals(BLACK_PLAYER, game.winner());
    }

    @Test
    void activeGameHasNoWinner() {
        ChessGame game = createGameWithRemainingTime(FIVE_MINUTES_IN_MILLIS, FIVE_MINUTES_IN_MILLIS);

        assertNull(game.winner());
        assertNull(game.finishMessage());
    }

    private static ChessGame createGameWithRemainingTime(long whiteMillis, long blackMillis) {
        Instant now = Instant.now();
        return new ChessGame("game-id", "ABC123", WHITE_PLAYER, BLACK_PLAYER, now,
                5, false, whiteMillis, blackMillis, now);
    }
}
