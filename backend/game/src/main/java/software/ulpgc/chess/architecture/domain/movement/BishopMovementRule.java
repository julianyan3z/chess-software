package software.ulpgc.chess.architecture.domain.movement;

/** Moves any distance along a diagonal. */
public final class BishopMovementRule implements PieceMovementRule {
    private final ClearPathChecker clearPathChecker = new ClearPathChecker();

    @Override
    public boolean allowsMovement(char[] board, PieceMovement movement) {
        return movement.isDiagonal() && clearPathChecker.isPathClear(board, movement);
    }
}
