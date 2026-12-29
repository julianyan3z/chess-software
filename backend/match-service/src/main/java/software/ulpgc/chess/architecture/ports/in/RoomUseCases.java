package software.ulpgc.chess.architecture.ports.in;

import software.ulpgc.chess.architecture.domain.ChessGame;

import java.io.IOException;
import java.util.List;

/** Operations the HTTP adapter can request from the room application. */
public interface RoomUseCases {
    ChessGame createRoom(String playerName) throws IOException;

    ChessGame createRoom(String playerName, int timeControlMinutes, boolean botGame) throws IOException;

    ChessGame joinRoom(String roomCode, String playerName) throws IOException;

    ChessGame playMove(String roomCode, String playerName, String from, String to) throws IOException;

    ChessGame getRoom(String roomCode) throws IOException;

    List<ChessGame> listRooms() throws IOException;
}
