package software.ulpgc.chess.architecture.usecases.room;

import software.ulpgc.chess.architecture.ports.out.RoomRepository;

import java.io.IOException;
import java.util.Locale;
import java.util.UUID;

/** Generates short room codes that are not in use. */
final class UniqueRoomCodeGenerator {
    private static final int ROOM_CODE_LENGTH = 6;
    private final RoomRepository roomRepository;

    UniqueRoomCodeGenerator(RoomRepository roomRepository) {
        this.roomRepository = roomRepository;
    }

    String generateUniqueRoomCode() throws IOException {
        String roomCode;
        do {
            roomCode = generateRandomRoomCode();
        } while (roomRepository.findByCode(roomCode).isPresent());
        return roomCode;
    }

    private String generateRandomRoomCode() {
        return UUID.randomUUID().toString().substring(0, ROOM_CODE_LENGTH).toUpperCase(Locale.ROOT);
    }
}
