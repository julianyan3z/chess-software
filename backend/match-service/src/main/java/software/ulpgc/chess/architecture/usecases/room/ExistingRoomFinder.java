package software.ulpgc.chess.architecture.usecases.room;

import software.ulpgc.chess.architecture.model.StoredRoom;
import software.ulpgc.chess.architecture.ports.out.RoomRepository;

import java.io.IOException;
import java.util.Locale;
import java.util.NoSuchElementException;

/** Finds a stored room or reports that it does not exist. */
final class ExistingRoomFinder {
    private final RoomRepository roomRepository;

    ExistingRoomFinder(RoomRepository roomRepository) {
        this.roomRepository = roomRepository;
    }

    StoredRoom findExistingRoom(String roomCode) throws IOException {
        String normalizedRoomCode = roomCode == null ? "" : roomCode.toUpperCase(Locale.ROOT);
        return roomRepository.findByCode(normalizedRoomCode)
                .orElseThrow(() -> new NoSuchElementException("No existe la sala " + roomCode + "."));
    }
}
