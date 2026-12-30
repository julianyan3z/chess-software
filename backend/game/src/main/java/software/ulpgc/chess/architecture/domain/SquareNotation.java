package software.ulpgc.chess.architecture.domain;

/** Converts between square names, such as "e4", and board positions from 0 (a8) to 63 (h1). */
final class SquareNotation {
    private static final int SQUARES_PER_SIDE = 8;
    private static final String VALID_SQUARE_NAME = "(?i)[a-h][1-8]";

    private SquareNotation() {
    }

    static int toBoardIndex(String squareName) {
        if (squareName == null || !squareName.matches(VALID_SQUARE_NAME)) {
            throw new IllegalArgumentException("Casilla inválida: use a1-h8.");
        }
        int column = Character.toLowerCase(squareName.charAt(0)) - 'a';
        int rank = Character.digit(squareName.charAt(1), 10);
        return (SQUARES_PER_SIDE - rank) * SQUARES_PER_SIDE + column;
    }

    static String toSquareName(int boardIndex) {
        char fileLetter = (char) ('a' + boardIndex % SQUARES_PER_SIDE);
        int rank = SQUARES_PER_SIDE - boardIndex / SQUARES_PER_SIDE;
        return "" + fileLetter + rank;
    }
}
