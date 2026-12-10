package software.ulpgc.chess.client.architecture.model;

import java.util.List;

/** Immutable representation of the match-service response used by the desktop UI. */
public record RoomSnapshot(String id, String code, String white, String black,
                           String createdAt, String status, String turn,
                           String currentPlayer, boolean check, String checkedPlayer,
                           List<String> board, List<String> moves,int timeControlMinutes,boolean botGame,
                           long whiteTimeMillis,long blackTimeMillis) {
    public RoomSnapshot {
        board = List.copyOf(board);
        moves = List.copyOf(moves);
    }

    public String summary() {
        String players = black == null ? white + " · esperando rival" : white + " vs " + black;
        return code + " · " + players + " · " + status;
    }
}
