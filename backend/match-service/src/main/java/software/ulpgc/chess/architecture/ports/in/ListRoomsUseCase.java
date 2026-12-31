package software.ulpgc.chess.architecture.ports.in;

import software.ulpgc.chess.architecture.domain.ChessGame;

import java.io.IOException;
import java.util.List;

/** Lists every registered game. */
public interface ListRoomsUseCase {
    List<ChessGame> listRooms() throws IOException;
}
