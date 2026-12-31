package software.ulpgc.chess.architecture.domain.movement;

/** Describes how one kind of piece moves, without considering the safety of its king. */
public interface PieceMovementRule {
    boolean allowsMovement(char[] board, PieceMovement movement);

    /** Tells whether the piece threatens the target square. Only pawns attack differently from how they move. */
    default boolean attacksTarget(char[] board, PieceMovement movement) {
        return allowsMovement(board, movement);
    }
}
