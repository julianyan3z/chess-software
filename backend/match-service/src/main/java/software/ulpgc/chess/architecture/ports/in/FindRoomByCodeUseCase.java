package software.ulpgc.chess.architecture.ports.in;

import software.ulpgc.chess.architecture.domain.ChessGame;

import java.io.IOException;

/** Finds the game of a room from its shared code. */
public interface FindRoomByCodeUseCase {
    ChessGame findRoomByCode(String roomCode) throws IOException;
}
