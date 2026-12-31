package software.ulpgc.chess.architecture.domain;

import java.util.Arrays;
import java.util.Locale;

/** Pieces that can replace a pawn when it reaches the last rank. */
public enum PromotionPiece {
    QUEEN('Q'), ROOK('R'), BISHOP('B'), KNIGHT('N');

    private final char pieceLetter;

    PromotionPiece(char pieceLetter) {
        this.pieceLetter = pieceLetter;
    }

    /** Players who do not choose a piece receive a queen. */
    public static PromotionPiece fromLetterOrQueen(String chosenLetter) {
        return chosenLetter == null || chosenLetter.isBlank() ? QUEEN : fromLetter(chosenLetter);
    }

    static PromotionPiece fromLetter(String chosenLetter) {
        return Arrays.stream(values())
                .filter(promotionPiece -> String.valueOf(promotionPiece.pieceLetter).equalsIgnoreCase(chosenLetter))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Pieza de promoción inválida: use Q, R, B o N."));
    }

    char boardLetter(boolean isWhitePiece) {
        return isWhitePiece ? pieceLetter : Character.toLowerCase(pieceLetter);
    }

    String notation() {
        return String.valueOf(pieceLetter).toLowerCase(Locale.ROOT);
    }
}
