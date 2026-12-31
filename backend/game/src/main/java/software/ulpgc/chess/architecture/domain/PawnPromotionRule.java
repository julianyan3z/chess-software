package software.ulpgc.chess.architecture.domain;

/** Detects the pawn moves that end on the last rank. */
final class PawnPromotionRule {
    private static final int SQUARES_PER_SIDE = 8;
    private static final int WHITE_PROMOTION_ROW = 0;
    private static final int BLACK_PROMOTION_ROW = 7;

    boolean requiresPromotion(char movingPiece, int targetIndex) {
        int targetRow = targetIndex / SQUARES_PER_SIDE;
        return movingPiece == 'P' && targetRow == WHITE_PROMOTION_ROW
                || movingPiece == 'p' && targetRow == BLACK_PROMOTION_ROW;
    }
}
