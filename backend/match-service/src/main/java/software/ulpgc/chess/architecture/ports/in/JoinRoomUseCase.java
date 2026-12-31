package software.ulpgc.chess.architecture.ports.in;

import software.ulpgc.chess.architecture.domain.ChessGame;

import java.io.IOException;

/** Adds the second player to a waiting room. */
public interface JoinRoomUseCase {
    ChessGame joinRoom(String roomCode, String joiningPlayerName) throws IOException;
}
