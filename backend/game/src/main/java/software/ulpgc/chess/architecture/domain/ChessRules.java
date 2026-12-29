package software.ulpgc.chess.architecture.domain;

/** Validates the chess moves supported by the current game. */
final class ChessRules {
    private final char[] board;

    ChessRules(char[] board) {
        this.board = board;
    }

    boolean allowsMove(char piece, int from, int to, char capturedPiece, boolean whiteSide) {
        if (!isLegalMove(piece, from, to, capturedPiece) || Character.toUpperCase(capturedPiece) == 'K') {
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
                && attacksSquare(piece, from, kingIndex);
    }

    private int findPiece(char pieceToFind) {
        for (int index = 0; index < board.length; index++) {
            if (board[index] == pieceToFind) {
                return index;
            }
        }
        return -1;
    }

    private boolean attacksSquare(char piece, int from, int target) {
        int fileChange = target % 8 - from % 8;
        int rankChange = target / 8 - from / 8;

        return switch (Character.toUpperCase(piece)) {
            case 'P' -> pawnAttacksSquare(piece, fileChange, rankChange);
            case 'N' -> Math.abs(fileChange) * Math.abs(rankChange) == 2;
            case 'K' -> Math.max(Math.abs(fileChange), Math.abs(rankChange)) == 1;
            case 'R' -> (fileChange == 0 || rankChange == 0) && pathIsClear(from, target);
            case 'B' -> Math.abs(fileChange) == Math.abs(rankChange) && pathIsClear(from, target);
            case 'Q' -> queenAttacksSquare(fileChange, rankChange) && pathIsClear(from, target);
            default -> false;
        };
    }

    private boolean pawnAttacksSquare(char pawn, int fileChange, int rankChange) {
        int forward = Character.isUpperCase(pawn) ? -1 : 1;
        return Math.abs(fileChange) == 1 && rankChange == forward;
    }

    private boolean isLegalMove(char piece, int from, int to, char capturedPiece) {
        int sourceFile = from % 8;
        int sourceRank = from / 8;
        int targetFile = to % 8;
        int targetRank = to / 8;
        int fileChange = targetFile - sourceFile;
        int rankChange = targetRank - sourceRank;

        if (fileChange == 0 && rankChange == 0) {
            return false;
        }

        return switch (Character.toUpperCase(piece)) {
            case 'P' -> canMovePawn(piece, sourceFile, sourceRank, fileChange, rankChange, capturedPiece);
            case 'N' -> Math.abs(fileChange) * Math.abs(rankChange) == 2;
            case 'K' -> Math.max(Math.abs(fileChange), Math.abs(rankChange)) == 1;
            case 'R' -> (fileChange == 0 || rankChange == 0) && pathIsClear(from, to);
            case 'B' -> Math.abs(fileChange) == Math.abs(rankChange) && pathIsClear(from, to);
            case 'Q' -> queenAttacksSquare(fileChange, rankChange) && pathIsClear(from, to);
            default -> false;
        };
    }

    private boolean queenAttacksSquare(int fileChange, int rankChange) {
        boolean straight = fileChange == 0 || rankChange == 0;
        boolean diagonal = Math.abs(fileChange) == Math.abs(rankChange);
        return straight || diagonal;
    }

    private boolean canMovePawn(char pawn, int sourceFile, int sourceRank,
                                int fileChange, int rankChange, char capturedPiece) {
        boolean whitePawn = Character.isUpperCase(pawn);
        int forward = whitePawn ? -1 : 1;
        int startingRank = whitePawn ? 6 : 1;

        if (fileChange == 0 && capturedPiece == 0 && rankChange == forward) {
            return true;
        }
        if (fileChange == 0 && capturedPiece == 0 && sourceRank == startingRank
                && rankChange == 2 * forward) {
            int middleSquare = (sourceRank + forward) * 8 + sourceFile;
            return board[middleSquare] == 0;
        }
        return Math.abs(fileChange) == 1 && rankChange == forward && capturedPiece != 0;
    }

    private boolean pathIsClear(int from, int to) {
        int sourceFile = from % 8;
        int sourceRank = from / 8;
        int targetFile = to % 8;
        int targetRank = to / 8;
        int fileStep = Integer.signum(targetFile - sourceFile);
        int rankStep = Integer.signum(targetRank - sourceRank);
        int file = sourceFile + fileStep;
        int rank = sourceRank + rankStep;

        while (file != targetFile || rank != targetRank) {
            if (board[rank * 8 + file] != 0) {
                return false;
            }
            file += fileStep;
            rank += rankStep;
        }
        return true;
    }
}
