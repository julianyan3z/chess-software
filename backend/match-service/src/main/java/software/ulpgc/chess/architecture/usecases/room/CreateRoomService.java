package software.ulpgc.chess.architecture.usecases.room;

import software.ulpgc.chess.architecture.domain.ChessGame;
import software.ulpgc.chess.architecture.ports.in.CreateRoomUseCase;
import software.ulpgc.chess.architecture.ports.out.RoomRepository;

import java.io.IOException;
import java.time.Instant;
import java.util.UUID;

/** Creates and stores a new room. */
public final class CreateRoomService implements CreateRoomUseCase {
    private static final String BOT_PLAYER_NAME = "Chess Bot";
    private final PlayerNameValidator playerNameValidator = new PlayerNameValidator();
    private final TimeControlValidator timeControlValidator = new TimeControlValidator();
    private final UniqueRoomCodeGenerator uniqueRoomCodeGenerator;
    private final RoomRepository roomRepository;

    public CreateRoomService(RoomRepository roomRepository) {
        this.roomRepository = roomRepository;
        this.uniqueRoomCodeGenerator = new UniqueRoomCodeGenerator(roomRepository);
    }

    @Override
    public ChessGame createRoom(String creatorName, int timeControlMinutes, boolean isBotGame) throws IOException {
        timeControlValidator.validateTimeControl(timeControlMinutes);
        String cleanCreatorName = playerNameValidator.validateAndCleanName(creatorName);
        String gameId = UUID.randomUUID().toString();
        String roomCode = uniqueRoomCodeGenerator.generateUniqueRoomCode();
        String opponentName = isBotGame ? BOT_PLAYER_NAME : null;
        ChessGame newGame = new ChessGame(gameId, roomCode, cleanCreatorName, opponentName,
                Instant.now(), timeControlMinutes, isBotGame);
        return roomRepository.insert(newGame).game();
    }
}
