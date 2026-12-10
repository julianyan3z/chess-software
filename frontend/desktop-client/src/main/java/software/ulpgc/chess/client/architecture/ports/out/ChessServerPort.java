package software.ulpgc.chess.client.architecture.ports.out;

import software.ulpgc.chess.client.architecture.model.RoomSnapshot;
import java.util.List;

/** Outgoing port implemented by the HTTP adapter. */
public interface ChessServerPort {
    String authenticate(String username, String password, boolean register);
    List<RoomSnapshot> listRooms();
    RoomSnapshot getRoom(String code);
    RoomSnapshot createRoom(String playerName);
    RoomSnapshot createRoom(String playerName,int timeControlMinutes,boolean botGame);
    RoomSnapshot joinRoom(String code, String playerName);
    RoomSnapshot move(String code, String playerName, String from, String to);
}
