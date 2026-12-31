package software.ulpgc.chess.architecture.domain;

import software.ulpgc.chess.architecture.domain.movement.PieceMovement;
import software.ulpgc.chess.architecture.domain.movement.PieceMovementRuleSelector;

/** Validates the chess moves supported by the current game. */
final class ChessRules {
    private final char[] board;
    private final PieceMovementRuleSelector movementRuleSelector = new PieceMovementRuleSelector();

    ChessRules(char[] board) {
        this.board = board;
    }

    boolean allowsMove(char piece, int from, int to, char capturedPiece, boolean whiteSide) {
        PieceMovement movement = new PieceMovement(from, to);
        boolean respectsMovementRule = !movement.staysInPlace()
                && movementRuleSelector.selectRuleFor(piece).allowsMovement(board, movement);
        if (!respectsMovementRule || Character.toUpperCase(capturedPiece) == 'K') {
            return false;
        }

        char originalTarget = board[to];
        board[to] = piece;
        board[from] = 0;
        boolean kingIsSafe = !isKingInCheck(whiteSide);
        board[from] = piece;
        board[to] = originalTarget;
        return kingIsSafe;
    }

    boolean hasLegalMove(boolean whiteSide) {
        for (int from = 0; from < board.length; from++) {
            char piece = board[from];
            if (piece == 0 || Character.isUpperCase(piece) != whiteSide) {
                continue;
            }
            if (pieceHasLegalMove(piece, from, whiteSide)) {
                return true;
            }
        }
        return false;
    }

    private boolean pieceHasLegalMove(char piece, int from, boolean whiteSide) {
        for (int to = 0; to < board.length; to++) {
            char target = board[to];
            if (isFriendlyPieceOrKing(target, whiteSide)) {
                continue;
            }
            if (allowsMove(piece, from, to, target, whiteSide)) {
                return true;
            }
        }
        return false;
    }

    private boolean isFriendlyPieceOrKing(char target, boolean whiteSide) {
        return target != 0 && (Character.isUpperCase(target) == whiteSide
                || Character.toUpperCase(target) == 'K');
    }

    boolean isKingInCheck(boolean whiteKing) {
        char king = whiteKing ? 'K' : 'k';
        int kingIndex = findPiece(king);
        if (kingIndex < 0) {
            return false;
        }

        for (int index = 0; index < board.length; index++) {
            char piece = board[index];
            if (isOpponentPieceAttackingKing(piece, index, whiteKing, kingIndex)) {
                return true;
            }
        }
        return false;
    }

    private boolean isOpponentPieceAttackingKing(char piece, int from, boolean whiteKing, int kingIndex) {
        return piece != 0 && Character.isUpperCase(piece) != whiteKing
                && movementRuleSelector.selectRuleFor(piece)
                .attacksTarget(board, new PieceMovement(from, kingIndex));
    }

    private int findPiece(char pieceToFind) {
        for (int index = 0; index < board.length; index++) {
            if (board[index] == pieceToFind) {
                return index;
            }
        }
        return -1;
    }
}
