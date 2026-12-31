package software.ulpgc.chess.architecture.domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PawnPromotionTest {
    private static final String WHITE_PLAYER = "white-player";
    private static final String BLACK_PLAYER = "black-player";
    private static final List<String> MOVES_BEFORE_PROMOTIONS = List.of(
            "a2a4", "h7h5", "a4a5", "h5h4", "a5a6", "h4h3", "a6b7", "h3g2");
    private ChessGame game;

    @BeforeEach
    void advanceBothPawnsToTheSeventhRank() {
        game = createGame();
        MOVES_BEFORE_PROMOTIONS.forEach(game::replay);
    }

    @Test
    void pawnBecomesAQueenByDefault() {
        game.move(WHITE_PLAYER, "b7", "a8");

        assertEquals("wQ", pieceAt("a8"));
        assertEquals("b7a8q", lastMove());
    }

    @Test
    void playersOfBothSidesChooseTheNewPiece() {
        game.move(WHITE_PLAYER, "b7", "a8", PromotionPiece.KNIGHT);
        game.move(BLACK_PLAYER, "g2", "h1", PromotionPiece.ROOK);

        assertEquals("wN", pieceAt("a8"));
        assertEquals("bR", pieceAt("h1"));
        assertEquals("g2h1r", lastMove());
    }

    @Test
    void promotedPieceMovesWithItsNewRules() {
        game.move(WHITE_PLAYER, "b7", "a8", PromotionPiece.BISHOP);
        game.move(BLACK_PLAYER, "g7", "g6");
        game.move(WHITE_PLAYER, "a8", "g2");

        assertEquals("wB", pieceAt("g2"));
    }

    @Test
    void normalMovesIgnoreThePromotionPiece() {
        game.move(WHITE_PLAYER, "b2", "b3", PromotionPiece.ROOK);

        assertEquals("wP", pieceAt("b3"));
        assertEquals("b2b3", lastMove());
    }

    @Test
    void savedGameKeepsThePromotedPiece() {
        game.move(WHITE_PLAYER, "b7", "a8", PromotionPiece.ROOK);

        ChessGame restoredGame = createGame();
        game.moves().forEach(restoredGame::replay);

        assertArrayEquals(game.board(), restoredGame.board());
        assertEquals(game.moves(), restoredGame.moves());
    }

    @Test
    void gamesSavedBeforePromotionsExistedKeepTheirPawn() {
        game.replay("b7a8");

        assertEquals("wP", pieceAt("a8"));
    }

    @Test
    void readsTheChosenPieceLetter() {
        assertEquals(PromotionPiece.QUEEN, PromotionPiece.fromLetterOrQueen(null));
        assertEquals(PromotionPiece.KNIGHT, PromotionPiece.fromLetterOrQueen("n"));
        assertThrows(IllegalArgumentException.class, () -> PromotionPiece.fromLetterOrQueen("K"));
    }

    private String pieceAt(String squareName) {
        return game.board()[SquareNotation.toBoardIndex(squareName)];
    }

    private String lastMove() {
        return game.moves().get(game.moves().size() - 1);
    }

    private static ChessGame createGame() {
        return new ChessGame("game-id", "ABC123", WHITE_PLAYER, BLACK_PLAYER, Instant.now());
    }
}
