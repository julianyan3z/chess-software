package software.ulpgc.chess.architecture.ports.in;

import software.ulpgc.chess.architecture.domain.ChessGame;

import java.io.IOException;

/** Plays a move and lets the bot answer when it takes part in the game. */
public interface PlayMoveUseCase {
    ChessGame playMove(String roomCode, String playerName, String originSquareName, String destinationSquareName) throws IOException;
}
