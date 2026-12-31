package software.ulpgc.chess.architecture.domain.movement;

/** Jumps two squares in one direction and one in the other. */
final class KnightMovementRule implements PieceMovementRule {
    private static final int JUMP_DISTANCE_PRODUCT = 2;

    @Override
    public boolean allowsMovement(char[] board, PieceMovement movement) {
        return movement.rowDistance() * movement.columnDistance() == JUMP_DISTANCE_PRODUCT;
    }
}
