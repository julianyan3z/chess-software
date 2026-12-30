package software.ulpgc.chess.architecture.domain;

import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ChessBotMoveSelectorTest {
    private final char[] board = new char[64];
    private final ChessBotMoveSelector botMoveSelector = new ChessBotMoveSelector(board, new ChessRules(board));

    @RepeatedTest(20)
    void prefersQuietMovesOverCaptures() {
        placePiece('p', "e5");
        placePiece('P', "d4");

        BotMove selectedMove = botMoveSelector.selectMove().orElseThrow();

        assertEquals("e4", selectedMove.targetSquareName());
    }

    @Test
    void capturesWhenThereIsNoQuietMove() {
        placePiece('p', "e5");
        placePiece('P', "e4");
        placePiece('P', "d4");

        BotMove selectedMove = botMoveSelector.selectMove().orElseThrow();

        assertEquals("d4", selectedMove.targetSquareName());
    }

    @Test
    void selectsNothingWithoutLegalMoves() {
        placePiece('p', "e5");
        placePiece('P', "e4");

        assertTrue(botMoveSelector.selectMove().isEmpty());
    }

    private void placePiece(char piece, String squareName) {
        board[SquareNotation.toBoardIndex(squareName)] = piece;
    }
}
