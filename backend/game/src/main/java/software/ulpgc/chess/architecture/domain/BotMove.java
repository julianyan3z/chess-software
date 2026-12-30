package software.ulpgc.chess.architecture.domain;

/** The board positions that define a move chosen by the bot. */
record BotMove(int sourceIndex, int targetIndex) {
    String sourceSquareName() {
        return SquareNotation.toSquareName(sourceIndex);
    }

    String targetSquareName() {
        return SquareNotation.toSquareName(targetIndex);
    }
}
