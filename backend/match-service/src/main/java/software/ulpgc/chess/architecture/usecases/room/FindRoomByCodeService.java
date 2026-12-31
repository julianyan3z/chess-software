package software.ulpgc.chess.architecture.usecases.room;

import software.ulpgc.chess.architecture.domain.ChessGame;
import software.ulpgc.chess.architecture.ports.in.FindRoomByCodeUseCase;
import software.ulpgc.chess.architecture.ports.out.RoomRepository;

import java.io.IOException;

/** Retrieves the current state of a room. */
public final class FindRoomByCodeService implements FindRoomByCodeUseCase {
    private final ExistingRoomFinder existingRoomFinder;

    public FindRoomByCodeService(RoomRepository roomRepository) {
        this.existingRoomFinder = new ExistingRoomFinder(roomRepository);
    }

    @Override
    public ChessGame findRoomByCode(String roomCode) throws IOException {
        return existingRoomFinder.findExistingRoom(roomCode).game();
    }
}
