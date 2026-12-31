package software.ulpgc.chess.architecture.domain.movement;

/** Checks that no piece stands between the source and the target of a straight or diagonal movement. */
final class ClearPathChecker {
    private static final int SQUARES_PER_SIDE = 8;
    private static final char EMPTY_SQUARE = 0;

    boolean isPathClear(char[] board, PieceMovement movement) {
        int rowStep = Integer.signum(movement.rowChange());
        int columnStep = Integer.signum(movement.columnChange());
        int indexStep = rowStep * SQUARES_PER_SIDE + columnStep;

        int currentIndex = movement.sourceIndex() + indexStep;
        while (currentIndex != movement.targetIndex()) {
            if (board[currentIndex] != EMPTY_SQUARE) {
                return false;
            }
            currentIndex += indexStep;
        }
        return true;
    }
}
