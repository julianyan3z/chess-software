package software.ulpgc.chess.architecture.usecases.room;

import software.ulpgc.chess.architecture.domain.ChessGame;
import software.ulpgc.chess.architecture.domain.PromotionPiece;
import software.ulpgc.chess.architecture.model.StoredRoom;
import software.ulpgc.chess.architecture.ports.in.PlayMoveUseCase;
import software.ulpgc.chess.architecture.ports.out.RoomRepository;

import java.io.IOException;

/** Plays a move, answers with the bot when needed and stores the game. */
public final class PlayMoveService implements PlayMoveUseCase {
    private final PlayerNameValidator playerNameValidator = new PlayerNameValidator();
    private final ExistingRoomFinder existingRoomFinder;
    private final RoomRepository roomRepository;
    private final BotTurnPlayer botTurnPlayer;

    public PlayMoveService(RoomRepository roomRepository, BotTurnPlayer botTurnPlayer) {
        this.roomRepository = roomRepository;
        this.existingRoomFinder = new ExistingRoomFinder(roomRepository);
        this.botTurnPlayer = botTurnPlayer;
    }

    @Override
    public ChessGame playMove(String roomCode, String playerName, String originSquareName,
                              String destinationSquareName, PromotionPiece promotionPiece) throws IOException {
        StoredRoom storedRoom = existingRoomFinder.findExistingRoom(roomCode);
        ChessGame game = storedRoom.game();
        game.move(playerNameValidator.validateAndCleanName(playerName),
                originSquareName, destinationSquareName, promotionPiece);
        botTurnPlayer.playBotTurnIfNeeded(game);
        return roomRepository.update(game, storedRoom.revision()).game();
    }
}
