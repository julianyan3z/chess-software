package software.ulpgc.chess.architecture.domain;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Holds the board, players, move history, and rules for one chess game. */
public final class ChessGame {
    private final String id;
    private final String code;
    private final String whitePlayer;
    private String blackPlayer;
    private final Instant createdAt;
    private final int timeControlMinutes;
    private final boolean botGame;
    private long whiteMillis;
    private long blackMillis;
    private Instant clockStartedAt;
    private final char[] board = new char[64];
    private final List<String> moves = new ArrayList<>();
    private boolean finished;
    private String finishReason;
    private boolean replaying;

    public ChessGame(String id, String code, String whitePlayer, String blackPlayer, Instant createdAt) {
        this(id,code,whitePlayer,blackPlayer,createdAt,10,false,600_000,600_000,null);
    }

    public ChessGame(String id, String code, String whitePlayer, String blackPlayer, Instant createdAt,
                     int timeControlMinutes, boolean botGame) {
        this(id,code,whitePlayer,blackPlayer,createdAt,timeControlMinutes,botGame,timeControlMinutes*60_000L,timeControlMinutes*60_000L,botGame?Instant.now():null);
    }

    public ChessGame(String id,String code,String whitePlayer,String blackPlayer,Instant createdAt,
                     int timeControlMinutes,boolean botGame,long whiteMillis,long blackMillis,Instant clockStartedAt) {
        this.id = id;
        this.code = code;
        this.whitePlayer = whitePlayer;
        this.blackPlayer = blackPlayer;
        this.createdAt = createdAt;
        this.timeControlMinutes=timeControlMinutes;
        this.botGame=botGame;
        this.whiteMillis=whiteMillis; this.blackMillis=blackMillis; this.clockStartedAt=clockStartedAt;
        setUpBoard();
    }

    private void setUpBoard() {
        String backRank = "RNBQKBNR";
        for (int file = 0; file < 8; file++) {
            board[file] = Character.toLowerCase(backRank.charAt(file));
            board[8 + file] = 'p';
            board[48 + file] = 'P';
            board[56 + file] = backRank.charAt(file);
        }
    }

    public void join(String playerName) {
        if(botGame) throw new IllegalStateException("Esta partida ya está configurada contra el bot.");
        if (blackPlayer != null) {
            throw new IllegalStateException("La sala ya tiene dos jugadores.");
        }
        if (whitePlayer.equalsIgnoreCase(playerName)) {
            throw new IllegalArgumentException("El creador ya ocupa el lado blanco.");
        }
        blackPlayer = playerName;
        clockStartedAt=Instant.now();
    }

    public void playBotMove() {
        if(!botGame || isWaiting() || isWhiteTurn() || finished) return;
        java.util.List<String> choices=new java.util.ArrayList<>();
        java.util.List<String> quietChoices=new java.util.ArrayList<>();
        for(int from=0;from<64;from++) for(int to=0;to<64;to++) {
            char piece=board[from], target=board[to];
            if(piece!='\0' && Character.isLowerCase(piece) && (target=='\0' || Character.isUpperCase(target))
                    && Character.toUpperCase(target)!='K' && isMoveAllowed(piece,from,to,target,false)) {
                choices.add(squareName(from)+squareName(to));
                if(target=='\0') quietChoices.add(squareName(from)+squareName(to));
            }
        }
        if(!choices.isEmpty()) {
            // Keep the beginner bot calm: it captures only when it has no quiet legal move.
            if(!quietChoices.isEmpty()) choices=quietChoices;
            String move=choices.get(java.util.concurrent.ThreadLocalRandom.current().nextInt(choices.size()));
            move("Chess Bot",move.substring(0,2),move.substring(2));
        }
    }

    public void move(String playerName, String from, String to) {
        if (finished) {
            throw new IllegalStateException("La partida ya terminó.");
        }
        if (isWaiting()) {
            throw new IllegalStateException("La sala necesita dos jugadores.");
        }

        int sourceIndex = squareIndex(from);
        int targetIndex = squareIndex(to);
        char movingPiece = board[sourceIndex];
        char capturedPiece = board[targetIndex];
        boolean whiteTurn = isWhiteTurn();

        checkPlayerTurn(playerName, whiteTurn);
        checkPieceOwnership(movingPiece, whiteTurn);
        checkTargetOwnership(capturedPiece, whiteTurn);
        if (Character.toUpperCase(capturedPiece) == 'K') {
            throw new IllegalArgumentException("El rey no se captura; la partida termina con jaque mate.");
        }
        checkMoveIsLegal(movingPiece, sourceIndex, targetIndex, capturedPiece, whiteTurn);

        if(!replaying) {
            updateClock(Instant.now());
            if((whiteTurn?whiteMillis:blackMillis)<=0) { finished=true; throw new IllegalStateException("Se agotó el tiempo de "+(whiteTurn?whitePlayer:blackPlayer)+"."); }
        }

        board[targetIndex] = movingPiece;
        board[sourceIndex] = 0;
        moves.add(from.toLowerCase() + to.toLowerCase());
        updateGameResult();
    }

    private void checkPlayerTurn(String playerName, boolean whiteTurn) {
        String expectedPlayer = whiteTurn ? whitePlayer : blackPlayer;
        if (!expectedPlayer.equalsIgnoreCase(playerName)) {
            throw new IllegalArgumentException("No es el turno de " + playerName + ".");
        }
    }

    private static void checkPieceOwnership(char piece, boolean whiteTurn) {
        if (piece == 0 || Character.isUpperCase(piece) != whiteTurn) {
            throw new IllegalArgumentException("La casilla de origen no contiene una pieza propia.");
        }
    }

    private static void checkTargetOwnership(char targetPiece, boolean whiteTurn) {
        if (targetPiece != 0 && Character.isUpperCase(targetPiece) == whiteTurn) {
            throw new IllegalArgumentException("No puedes capturar una pieza propia.");
        }
    }

    private void checkMoveIsLegal(char piece, int from, int to, char capturedPiece, boolean whiteTurn) {
        if (!isMoveAllowed(piece, from, to, capturedPiece, whiteTurn)) {
            throw new IllegalArgumentException("Ese movimiento es ilegal o deja a tu rey en jaque.");
        }
    }

    private boolean isMoveAllowed(char piece, int from, int to, char capturedPiece, boolean whiteSide) {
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

    private void updateGameResult() {
        boolean sideToMoveIsWhite = isWhiteTurn();
        if (hasLegalMove(sideToMoveIsWhite)) {
            return;
        }
        finished = true;
        finishReason = isKingInCheck(sideToMoveIsWhite) ? "CHECKMATE" : "STALEMATE";
    }

    private boolean hasLegalMove(boolean whiteSide) {
        for (int from = 0; from < board.length; from++) {
            char piece = board[from];
            if (piece == 0 || Character.isUpperCase(piece) != whiteSide) {
                continue;
            }
            for (int to = 0; to < board.length; to++) {
                char target = board[to];
                if (target != 0 && (Character.isUpperCase(target) == whiteSide
                        || Character.toUpperCase(target) == 'K')) {
                    continue;
                }
                if (isMoveAllowed(piece, from, to, target, whiteSide)) {
                    return true;
                }
            }
        }
        return false;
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

        switch (Character.toUpperCase(piece)) {
            case 'P':
                return canMovePawn(piece, sourceFile, sourceRank, fileChange, rankChange, capturedPiece);
            case 'N':
                return Math.abs(fileChange) * Math.abs(rankChange) == 2;
            case 'K':
                return Math.max(Math.abs(fileChange), Math.abs(rankChange)) == 1;
            case 'R':
                return (fileChange == 0 || rankChange == 0) && pathIsClear(from, to);
            case 'B':
                return Math.abs(fileChange) == Math.abs(rankChange) && pathIsClear(from, to);
            case 'Q':
                boolean straight = fileChange == 0 || rankChange == 0;
                boolean diagonal = Math.abs(fileChange) == Math.abs(rankChange);
                return (straight || diagonal) && pathIsClear(from, to);
            default:
                return false;
        }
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

    /** Returns the player whose king is currently attacked, or {@code null}. */
    public String checkedPlayer() {
        if (isWaiting()) {
            return null;
        }

        if (isKingInCheck(true)) {
            return whitePlayer;
        }
        if (isKingInCheck(false)) {
            return blackPlayer;
        }
        return null;
    }

    private boolean isKingInCheck(boolean whiteKing) {
        char king = whiteKing ? 'K' : 'k';
        int kingIndex = findPiece(king);
        if (kingIndex < 0) {
            return false;
        }

        for (int index = 0; index < board.length; index++) {
            char piece = board[index];
            if (piece != 0 && Character.isUpperCase(piece) != whiteKing
                    && attacksSquare(piece, index, kingIndex)) {
                return true;
            }
        }
        return false;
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

        switch (Character.toUpperCase(piece)) {
            case 'P':
                int forward = Character.isUpperCase(piece) ? -1 : 1;
                return Math.abs(fileChange) == 1 && rankChange == forward;
            case 'N':
                return Math.abs(fileChange) * Math.abs(rankChange) == 2;
            case 'K':
                return Math.max(Math.abs(fileChange), Math.abs(rankChange)) == 1;
            case 'R':
                return (fileChange == 0 || rankChange == 0) && pathIsClear(from, target);
            case 'B':
                return Math.abs(fileChange) == Math.abs(rankChange) && pathIsClear(from, target);
            case 'Q':
                boolean straight = fileChange == 0 || rankChange == 0;
                boolean diagonal = Math.abs(fileChange) == Math.abs(rankChange);
                return (straight || diagonal) && pathIsClear(from, target);
            default:
                return false;
        }
    }

    private boolean isWhiteTurn() {
        return moves.size() % 2 == 0;
    }

    private static int squareIndex(String square) {
        if (square == null || !square.matches("(?i)[a-h][1-8]")) {
            throw new IllegalArgumentException("Casilla inválida: use a1-h8.");
        }
        int file = Character.toLowerCase(square.charAt(0)) - 'a';
        int rank = Character.digit(square.charAt(1), 10);
        return (8 - rank) * 8 + file;
    }

    private static String squareName(int index) {
        return ""+(char)('a'+index%8)+(8-index/8);
    }

    public void replay(String move) {
        replaying=true;
        try { move(currentPlayer(), move.substring(0, 2), move.substring(2, 4)); }
        finally { replaying=false; }
    }

    public String[] board() {
        String[] result = new String[64];
        for (int index = 0; index < board.length; index++) {
            char piece = board[index];
            result[index] = piece == 0 ? ""
                    : (Character.isUpperCase(piece) ? "w" : "b") + Character.toUpperCase(piece);
        }
        return result;
    }

    public String currentTurn() {
        return isWhiteTurn() ? "WHITE" : "BLACK";
    }

    public String currentPlayer() {
        return isWhiteTurn() ? whitePlayer : blackPlayer;
    }

    public boolean isWaiting() {
        return blackPlayer == null;
    }

    public String status() {
        if (finished) {
            return "FINISHED";
        }
        if(!isWaiting() && (whiteTimeLeftMillis()<=0 || blackTimeLeftMillis()<=0)) return "FINISHED";
        return isWaiting() ? "WAITING" : "ACTIVE";
    }

    public String finishReason() {
        if (finishReason != null) {
            return finishReason;
        }
        if (!isWaiting() && (whiteTimeLeftMillis() <= 0 || blackTimeLeftMillis() <= 0)) {
            return "TIMEOUT";
        }
        return null;
    }

    public String winner() {
        if ("CHECKMATE".equals(finishReason)) {
            return isWhiteTurn() ? blackPlayer : whitePlayer;
        }
        if ("TIMEOUT".equals(finishReason)) {
            return isWhiteTurn() ? blackPlayer : whitePlayer;
        }
        return null;
    }

    public String finishMessage() {
        return switch (finishReason() == null ? "" : finishReason()) {
            case "CHECKMATE" -> "Jaque mate: gana " + winner() + ".";
            case "STALEMATE" -> "Tablas por ahogado.";
            case "TIMEOUT" -> "Se agotó el tiempo: gana " + winner() + ".";
            default -> null;
        };
    }

    private void updateClock(Instant now) {
        if(clockStartedAt==null || isWaiting() || finished) return;
        long elapsed=Math.max(0,java.time.Duration.between(clockStartedAt,now).toMillis());
        if(isWhiteTurn()) whiteMillis=Math.max(0,whiteMillis-elapsed); else blackMillis=Math.max(0,blackMillis-elapsed);
        clockStartedAt=now;
    }
    public long whiteTimeLeftMillis() { return timeLeft(true); }
    public long blackTimeLeftMillis() { return timeLeft(false); }
    private long timeLeft(boolean whiteSide) {
        long remaining=whiteSide?whiteMillis:blackMillis;
        if(clockStartedAt!=null && !isWaiting() && !finished && isWhiteTurn()==whiteSide)
            remaining-=Math.max(0,java.time.Duration.between(clockStartedAt,Instant.now()).toMillis());
        return Math.max(0,remaining);
    }

    public String id() { return id; }
    public String code() { return code; }
    public String white() { return whitePlayer; }
    public String black() { return blackPlayer; }
    public Instant createdAt() { return createdAt; }
    public int timeControlMinutes() { return timeControlMinutes; }
    public boolean botGame() { return botGame; }
    public long storedWhiteMillis() { return whiteMillis; }
    public long storedBlackMillis() { return blackMillis; }
    public Instant clockStartedAt() { return clockStartedAt; }
    public List<String> moves() { return Collections.unmodifiableList(moves); }
}
