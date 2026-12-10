package software.ulpgc.chess.architecture.ports.out;

import software.ulpgc.chess.architecture.domain.ChessGame;
import software.ulpgc.chess.architecture.model.StoredRoom;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

/** Storage contract used by the room service. */
public interface RoomRepository {
    Optional<StoredRoom> findByCode(String roomCode) throws IOException;

    List<StoredRoom> findAll() throws IOException;

    StoredRoom insert(ChessGame game) throws IOException;

    StoredRoom update(ChessGame game, int expectedRevision) throws IOException;
}
