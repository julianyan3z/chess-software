package software.ulpgc.chess.architecture.domain.movement;

/** Moves any distance along a row or a column. */
public final class RookMovementRule implements PieceMovementRule {
    private final ClearPathChecker clearPathChecker = new ClearPathChecker();

    @Override
    public boolean allowsMovement(char[] board, PieceMovement movement) {
        return movement.isStraight() && clearPathChecker.isPathClear(board, movement);
    }
}
