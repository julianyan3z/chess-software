package software.ulpgc.chess.architecture.domain.movement;

/** Selects the movement rule that corresponds to each piece letter. */
public final class PieceMovementRuleSelector {
    private final PieceMovementRule whitePawnRule = PawnMovementRule.forWhitePawns();
    private final PieceMovementRule blackPawnRule = PawnMovementRule.forBlackPawns();
    private final PieceMovementRule knightRule = new KnightMovementRule();
    private final PieceMovementRule bishopRule = new BishopMovementRule();
    private final PieceMovementRule rookRule = new RookMovementRule();
    private final PieceMovementRule queenRule = new QueenMovementRule();
    private final PieceMovementRule kingRule = new KingMovementRule();

    /** Uppercase letters are white pieces and lowercase letters are black pieces. */
    public PieceMovementRule selectRuleFor(char piece) {
        return switch (piece) {
            case 'P' -> whitePawnRule;
            case 'p' -> blackPawnRule;
            case 'N', 'n' -> knightRule;
            case 'B', 'b' -> bishopRule;
            case 'R', 'r' -> rookRule;
            case 'Q', 'q' -> queenRule;
            case 'K', 'k' -> kingRule;
            default -> throw new IllegalArgumentException("Pieza desconocida: " + piece + ".");
        };
    }
}
