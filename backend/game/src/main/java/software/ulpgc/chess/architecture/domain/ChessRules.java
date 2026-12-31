package software.ulpgc.chess.architecture.domain;

import software.ulpgc.chess.architecture.domain.movement.CheckDetector;
import software.ulpgc.chess.architecture.domain.movement.PieceMovement;
import software.ulpgc.chess.architecture.domain.movement.PieceMovementRuleSelector;

/** Decides which moves are legal, combining the piece rules with the safety of the king. */
final class ChessRules {
    private static final char EMPTY_SQUARE = 0;
    private final char[] board;
    private final PieceMovementRuleSelector movementRuleSelector = new PieceMovementRuleSelector();
    private final CheckDetector checkDetector;

    ChessRules(char[] board) {
        this.board = board;
        this.checkDetector = new CheckDetector(board, movementRuleSelector);
    }

    boolean allowsMove(char movingPiece, int sourceIndex, int targetIndex, char targetPiece, boolean isWhiteSide) {
        PieceMovement movement = new PieceMovement(sourceIndex, targetIndex);
        return !movement.staysInPlace()
                && !isKing(targetPiece)
                && movementRuleSelector.selectRuleFor(movingPiece).allowsMovement(board, movement)
                && keepsOwnKingSafe(movement, isWhiteSide);
    }

    boolean hasLegalMove(boolean isWhiteSide) {
        for (int sourceIndex = 0; sourceIndex < board.length; sourceIndex++) {
            if (hasPieceOfSideAt(sourceIndex, isWhiteSide) && pieceHasLegalMove(sourceIndex, isWhiteSide)) {
                return true;
            }
        }
        return false;
    }

    boolean isKingInCheck(boolean isWhiteKing) {
        return checkDetector.isKingInCheck(isWhiteKing);
    }

    private boolean pieceHasLegalMove(int sourceIndex, boolean isWhiteSide) {
        for (int targetIndex = 0; targetIndex < board.length; targetIndex++) {
            if (!hasPieceOfSideAt(targetIndex, isWhiteSide)
                    && allowsMove(board[sourceIndex], sourceIndex, targetIndex, board[targetIndex], isWhiteSide)) {
                return true;
            }
        }
        return false;
    }

    /** Tries the move on the board, checks the king and restores the original position. */
    private boolean keepsOwnKingSafe(PieceMovement movement, boolean isWhiteSide) {
        char movingPiece = board[movement.sourceIndex()];
        char targetPiece = board[movement.targetIndex()];
        board[movement.targetIndex()] = movingPiece;
        board[movement.sourceIndex()] = EMPTY_SQUARE;
        boolean isOwnKingSafe = !checkDetector.isKingInCheck(isWhiteSide);
        board[movement.sourceIndex()] = movingPiece;
        board[movement.targetIndex()] = targetPiece;
        return isOwnKingSafe;
    }

    private boolean hasPieceOfSideAt(int boardIndex, boolean isWhiteSide) {
        char piece = board[boardIndex];
        return piece != EMPTY_SQUARE && Character.isUpperCase(piece) == isWhiteSide;
    }

    private static boolean isKing(char piece) {
        return Character.toUpperCase(piece) == 'K';
    }
}
