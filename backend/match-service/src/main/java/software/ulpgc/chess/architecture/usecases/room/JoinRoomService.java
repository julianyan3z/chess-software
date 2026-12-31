package software.ulpgc.chess.architecture.usecases.room;

import software.ulpgc.chess.architecture.domain.ChessGame;
import software.ulpgc.chess.architecture.model.StoredRoom;
import software.ulpgc.chess.architecture.ports.in.JoinRoomUseCase;
import software.ulpgc.chess.architecture.ports.out.RoomRepository;

import java.io.IOException;

/** Adds the second player to a room and stores the change. */
public final class JoinRoomService implements JoinRoomUseCase {
    private final PlayerNameValidator playerNameValidator = new PlayerNameValidator();
    private final ExistingRoomFinder existingRoomFinder;
    private final RoomRepository roomRepository;

    public JoinRoomService(RoomRepository roomRepository) {
        this.roomRepository = roomRepository;
        this.existingRoomFinder = new ExistingRoomFinder(roomRepository);
    }

    @Override
    public ChessGame joinRoom(String roomCode, String joiningPlayerName) throws IOException {
        StoredRoom storedRoom = existingRoomFinder.findExistingRoom(roomCode);
        ChessGame game = storedRoom.game();
        game.join(playerNameValidator.validateAndCleanName(joiningPlayerName));
        return roomRepository.update(game, storedRoom.revision()).game();
    }
}
