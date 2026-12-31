package software.ulpgc.chess.architecture.domain.movement;

/** Moves the pawns of one side. En passant and promotion are not supported. */
final class PawnMovementRule implements PieceMovementRule {
    private static final char EMPTY_SQUARE = 0;
    private final int forwardRowStep;
    private final int startingRow;

    private PawnMovementRule(int forwardRowStep, int startingRow) {
        this.forwardRowStep = forwardRowStep;
        this.startingRow = startingRow;
    }

    static PawnMovementRule forWhitePawns() {
        return new PawnMovementRule(-1, 6);
    }

    static PawnMovementRule forBlackPawns() {
        return new PawnMovementRule(1, 1);
    }

    @Override
    public boolean allowsMovement(char[] board, PieceMovement movement) {
        return isSingleAdvance(board, movement)
                || isInitialDoubleAdvance(board, movement)
                || isCapture(board, movement);
    }

    @Override
    public boolean attacksTarget(char[] board, PieceMovement movement) {
        return movement.columnDistance() == 1 && movement.rowChange() == forwardRowStep;
    }

    private boolean isSingleAdvance(char[] board, PieceMovement movement) {
        return movement.columnChange() == 0
                && movement.rowChange() == forwardRowStep
                && board[movement.targetIndex()] == EMPTY_SQUARE;
    }

    private boolean isInitialDoubleAdvance(char[] board, PieceMovement movement) {
        return movement.columnChange() == 0
                && movement.rowChange() == 2 * forwardRowStep
                && movement.sourceRow() == startingRow
                && board[intermediateIndex(movement)] == EMPTY_SQUARE
                && board[movement.targetIndex()] == EMPTY_SQUARE;
    }

    private boolean isCapture(char[] board, PieceMovement movement) {
        return attacksTarget(board, movement) && board[movement.targetIndex()] != EMPTY_SQUARE;
    }

    private int intermediateIndex(PieceMovement movement) {
        return (movement.sourceIndex() + movement.targetIndex()) / 2;
    }
}
