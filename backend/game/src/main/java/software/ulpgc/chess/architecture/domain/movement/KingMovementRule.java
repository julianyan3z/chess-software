package software.ulpgc.chess.architecture.domain.movement;

/** Moves one square in any direction. Castling is not supported. */
final class KingMovementRule implements PieceMovementRule {
    @Override
    public boolean allowsMovement(char[] board, PieceMovement movement) {
        return Math.max(movement.rowDistance(), movement.columnDistance()) == 1;
    }
}
