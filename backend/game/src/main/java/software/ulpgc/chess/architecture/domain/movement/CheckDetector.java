package software.ulpgc.chess.architecture.domain.movement;

/** Detects whether a king is under attack. */
public final class CheckDetector {
    private static final int KING_NOT_FOUND = -1;
    private static final char EMPTY_SQUARE = 0;
    private final char[] board;
    private final PieceMovementRuleSelector movementRuleSelector;

    public CheckDetector(char[] board, PieceMovementRuleSelector movementRuleSelector) {
        this.board = board;
        this.movementRuleSelector = movementRuleSelector;
    }

    public boolean isKingInCheck(boolean isWhiteKing) {
        int kingIndex = findKingIndex(isWhiteKing);
        if (kingIndex == KING_NOT_FOUND) {
            return false;
        }
        for (int attackerIndex = 0; attackerIndex < board.length; attackerIndex++) {
            if (hasOpponentPieceAt(attackerIndex, isWhiteKing) && attacksKing(attackerIndex, kingIndex)) {
                return true;
            }
        }
        return false;
    }

    private int findKingIndex(boolean isWhiteKing) {
        char kingLetter = isWhiteKing ? 'K' : 'k';
        for (int boardIndex = 0; boardIndex < board.length; boardIndex++) {
            if (board[boardIndex] == kingLetter) {
                return boardIndex;
            }
        }
        return KING_NOT_FOUND;
    }

    private boolean hasOpponentPieceAt(int boardIndex, boolean isWhiteKing) {
        char piece = board[boardIndex];
        return piece != EMPTY_SQUARE && Character.isUpperCase(piece) != isWhiteKing;
    }

    private boolean attacksKing(int attackerIndex, int kingIndex) {
        return movementRuleSelector.selectRuleFor(board[attackerIndex])
                .attacksTarget(board, new PieceMovement(attackerIndex, kingIndex));
    }
}
