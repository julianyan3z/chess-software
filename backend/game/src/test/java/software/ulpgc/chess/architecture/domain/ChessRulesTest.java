package software.ulpgc.chess.architecture.domain;

import org.junit.jupiter.api.Test;

import java.util.Set;
import java.util.TreeSet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ChessRulesTest {
    private final char[] board = new char[64];
    private final ChessRules rules = new ChessRules(board);

    @Test
    void rookMovesAlongRowsAndColumnsUntilBlocked() {
        placePiece('R', "a1");
        placePiece('P', "a3");
        placePiece('p', "c1");

        assertEquals(Set.of("a2", "b1", "c1"), findWhiteTargetsFrom("a1"));
    }

    @Test
    void bishopMovesAlongDiagonalsUntilBlocked() {
        placePiece('B', "a1");
        placePiece('p', "c3");

        assertEquals(Set.of("b2", "c3"), findWhiteTargetsFrom("a1"));
    }

    @Test
    void queenCombinesRookAndBishopMoves() {
        placePiece('Q', "a1");
        placePiece('p', "a2");
        placePiece('p', "b1");
        placePiece('p', "b2");

        assertEquals(Set.of("a2", "b1", "b2"), findWhiteTargetsFrom("a1"));
    }

    @Test
    void knightJumpsOverOtherPieces() {
        placePiece('N', "a1");
        placePiece('P', "a2");
        placePiece('P', "b1");
        placePiece('P', "b2");

        assertEquals(Set.of("b3", "c2"), findWhiteTargetsFrom("a1"));
    }

    @Test
    void kingMovesOneSquareAndAvoidsAttackedSquares() {
        placePiece('K', "a1");
        placePiece('r', "b8");

        assertEquals(Set.of("a2"), findWhiteTargetsFrom("a1"));
    }

    @Test
    void pawnAdvancesOneOrTwoSquaresFromItsStartingRow() {
        placePiece('P', "e2");
        placePiece('P', "a3");

        assertEquals(Set.of("e3", "e4"), findWhiteTargetsFrom("e2"));
        assertEquals(Set.of("a4"), findWhiteTargetsFrom("a3"));
    }

    @Test
    void pawnCapturesDiagonallyAndCannotAdvanceWhenBlocked() {
        placePiece('P', "e2");
        placePiece('p', "e3");
        placePiece('p', "d3");

        assertEquals(Set.of("d3"), findWhiteTargetsFrom("e2"));
    }

    @Test
    void pieceCannotStayInPlace() {
        placePiece('Q', "d4");
        int queenIndex = SquareNotation.toBoardIndex("d4");

        assertFalse(rules.allowsMove('Q', queenIndex, queenIndex, 'Q', true));
    }

    @Test
    void pinnedPieceCannotExposeItsKing() {
        placePiece('K', "e1");
        placePiece('N', "e2");
        placePiece('r', "e8");

        assertTrue(findWhiteTargetsFrom("e2").isEmpty());
    }

    @Test
    void detectsCheckOnlyWhenTheAttackIsNotBlocked() {
        placePiece('K', "e1");
        placePiece('r', "e8");
        assertTrue(rules.isKingInCheck(true));

        placePiece('P', "e2");
        assertFalse(rules.isKingInCheck(true));
    }

    @Test
    void pawnGivesCheckDiagonallyButNotForwards() {
        placePiece('K', "e4");
        placePiece('p', "e5");
        assertFalse(rules.isKingInCheck(true));

        placePiece('p', "d5");
        assertTrue(rules.isKingInCheck(true));
    }

    @Test
    void corneredKingWithoutEscapeHasNoLegalMove() {
        placePiece('K', "a1");
        placePiece('q', "b3");

        assertFalse(rules.hasLegalMove(true));
    }

    private void placePiece(char piece, String squareName) {
        board[SquareNotation.toBoardIndex(squareName)] = piece;
    }

    private Set<String> findWhiteTargetsFrom(String sourceSquareName) {
        int sourceIndex = SquareNotation.toBoardIndex(sourceSquareName);
        Set<String> targetSquareNames = new TreeSet<>();
        for (int targetIndex = 0; targetIndex < board.length; targetIndex++) {
            char targetPiece = board[targetIndex];
            boolean isOwnPiece = Character.isUpperCase(targetPiece);
            if (!isOwnPiece && rules.allowsMove(board[sourceIndex], sourceIndex, targetIndex, targetPiece, true)) {
                targetSquareNames.add(SquareNotation.toSquareName(targetIndex));
            }
        }
        return targetSquareNames;
    }
}
