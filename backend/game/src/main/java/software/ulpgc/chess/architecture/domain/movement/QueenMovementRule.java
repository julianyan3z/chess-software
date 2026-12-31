package software.ulpgc.chess.architecture.domain.movement;

/** Moves any distance in a straight line or along a diagonal. */
public final class QueenMovementRule implements PieceMovementRule {
    private final ClearPathChecker clearPathChecker = new ClearPathChecker();

    @Override
    public boolean allowsMovement(char[] board, PieceMovement movement) {
        return (movement.isStraight() || movement.isDiagonal()) && clearPathChecker.isPathClear(board, movement);
    }
}
