package software.ulpgc.chess.architecture.domain;

import java.util.Locale;
import java.util.Optional;

/** A move written as in the saved history, such as "e2e4" or "e7e8q" when a pawn is promoted. */
record MoveNotation(String sourceSquareName, String targetSquareName, Optional<PromotionPiece> promotionPiece) {
    private static final int SQUARE_NAME_LENGTH = 2;
    private static final int SQUARES_LENGTH = 2 * SQUARE_NAME_LENGTH;

    /** Games saved before promotions existed have no piece letter, so their pawns stay as pawns. */
    static MoveNotation parse(String savedMove) {
        String promotionLetter = savedMove.substring(SQUARES_LENGTH);
        return new MoveNotation(
                savedMove.substring(0, SQUARE_NAME_LENGTH),
                savedMove.substring(SQUARE_NAME_LENGTH, SQUARES_LENGTH),
                promotionLetter.isEmpty()
                        ? Optional.empty()
                        : Optional.of(PromotionPiece.fromLetter(promotionLetter)));
    }

    String write() {
        return (sourceSquareName + targetSquareName).toLowerCase(Locale.ROOT)
                + promotionPiece.map(PromotionPiece::notation).orElse("");
    }
}
