package software.ulpgc.chess.architecture.ports.in;

import software.ulpgc.chess.architecture.domain.ChessGame;

import java.io.IOException;

/** Creates a room for two players or against the bot. */
public interface CreateRoomUseCase {
    ChessGame createRoom(String creatorName, int timeControlMinutes, boolean isBotGame) throws IOException;
}
