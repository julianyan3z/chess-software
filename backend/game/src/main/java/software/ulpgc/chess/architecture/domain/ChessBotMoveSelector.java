package software.ulpgc.chess.architecture.domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;

/** Chooses a random legal move for the bot, which always plays the black pieces. */
final class ChessBotMoveSelector {
    private static final char EMPTY_SQUARE = 0;
    private final char[] board;
    private final ChessRules rules;

    ChessBotMoveSelector(char[] board, ChessRules rules) {
        this.board = board;
        this.rules = rules;
    }

    /** Keeps the beginner bot calm: it captures only when it has no quiet legal move. */
    Optional<BotMove> selectMove() {
        List<BotMove> legalMoves = findLegalMoves();
        List<BotMove> quietMoves = legalMoves.stream()
                .filter(move -> board[move.targetIndex()] == EMPTY_SQUARE)
                .toList();
        return selectRandomMove(quietMoves.isEmpty() ? legalMoves : quietMoves);
    }

    private List<BotMove> findLegalMoves() {
        List<BotMove> legalMoves = new ArrayList<>();
        for (int sourceIndex = 0; sourceIndex < board.length; sourceIndex++) {
            if (!isBlackPiece(board[sourceIndex])) {
                continue;
            }
            for (int targetIndex = 0; targetIndex < board.length; targetIndex++) {
                if (isLegalBotMove(sourceIndex, targetIndex)) {
                    legalMoves.add(new BotMove(sourceIndex, targetIndex));
                }
            }
        }
        return legalMoves;
    }

    private boolean isLegalBotMove(int sourceIndex, int targetIndex) {
        char targetPiece = board[targetIndex];
        return !isBlackPiece(targetPiece)
                && rules.allowsMove(board[sourceIndex], sourceIndex, targetIndex, targetPiece, false);
    }

    private static boolean isBlackPiece(char piece) {
        return Character.isLowerCase(piece);
    }

    private static Optional<BotMove> selectRandomMove(List<BotMove> candidateMoves) {
        if (candidateMoves.isEmpty()) {
            return Optional.empty();
        }
        int randomPosition = ThreadLocalRandom.current().nextInt(candidateMoves.size());
        return Optional.of(candidateMoves.get(randomPosition));
    }
}
