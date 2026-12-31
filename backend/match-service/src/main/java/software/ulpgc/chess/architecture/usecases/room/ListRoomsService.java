package software.ulpgc.chess.architecture.usecases.room;

import software.ulpgc.chess.architecture.domain.ChessGame;
import software.ulpgc.chess.architecture.model.StoredRoom;
import software.ulpgc.chess.architecture.ports.in.ListRoomsUseCase;
import software.ulpgc.chess.architecture.ports.out.RoomRepository;

import java.io.IOException;
import java.util.List;

/** Retrieves every registered game, newest first. */
public final class ListRoomsService implements ListRoomsUseCase {
    private final RoomRepository roomRepository;

    public ListRoomsService(RoomRepository roomRepository) {
        this.roomRepository = roomRepository;
    }

    @Override
    public List<ChessGame> listRooms() throws IOException {
        return roomRepository.findAll().stream().map(StoredRoom::game).toList();
    }
}
