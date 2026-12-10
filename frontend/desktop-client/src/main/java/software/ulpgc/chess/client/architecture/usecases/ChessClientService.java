package software.ulpgc.chess.client.architecture.usecases;

import software.ulpgc.chess.client.architecture.model.RoomSnapshot;
import software.ulpgc.chess.client.architecture.ports.out.ChessServerPort;

import java.util.List;

/** Frontend use cases, kept independent from Swing and HTTP. */
public final class ChessClientService {
    private final ChessServerPort server;
    public ChessClientService(ChessServerPort server) {
        this.server = server;
    }

    public List<RoomSnapshot> listRooms() {
        return server.listRooms();
    }

    public String authenticate(String username,String password,boolean register) {
        return server.authenticate(username,password,register);
    }

    public RoomSnapshot getRoom(String roomCode) {
        return server.getRoom(roomCode);
    }

    public RoomSnapshot createRoom(String playerName) {
        return server.createRoom(playerName);
    }

    public RoomSnapshot createRoom(String playerName,int minutes,boolean bot) {
        return server.createRoom(playerName,minutes,bot);
    }

    public RoomSnapshot joinRoom(String roomCode, String playerName) {
        return server.joinRoom(roomCode, playerName);
    }

    public RoomSnapshot playMove(String roomCode, String playerName, String from, String to) {
        return server.move(roomCode, playerName, from, to);
    }
}
