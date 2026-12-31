package software.ulpgc.chess.architecture.usecases.room;

import software.ulpgc.chess.architecture.domain.ChessGame;
import software.ulpgc.chess.architecture.model.StoredRoom;
import software.ulpgc.chess.architecture.ports.out.RoomRepository;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Test double that replaces the SQLite adapter without changing the use cases. */
final class InMemoryRoomRepository implements RoomRepository {
    private final Map<String, StoredRoom> roomsByCode = new LinkedHashMap<>();

    @Override
    public Optional<StoredRoom> findByCode(String roomCode) {
        return Optional.ofNullable(roomsByCode.get(roomCode));
    }

    @Override
    public List<StoredRoom> findAll() {
        return List.copyOf(roomsByCode.values());
    }

    @Override
    public StoredRoom insert(ChessGame game) {
        return save(game, 0);
    }

    @Override
    public StoredRoom update(ChessGame game, int expectedRevision) {
        if (roomsByCode.get(game.code()).revision() != expectedRevision) {
            throw new IllegalStateException("The room was changed by another request.");
        }
        return save(game, expectedRevision + 1);
    }

    private StoredRoom save(ChessGame game, int revision) {
        StoredRoom storedRoom = new StoredRoom(game, revision);
        roomsByCode.put(game.code(), storedRoom);
        return storedRoom;
    }
}
