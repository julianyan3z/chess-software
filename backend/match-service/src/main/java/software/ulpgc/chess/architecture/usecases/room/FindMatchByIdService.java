package software.ulpgc.chess.architecture.usecases.room;

import software.ulpgc.chess.architecture.domain.ChessGame;
import software.ulpgc.chess.architecture.model.StoredRoom;
import software.ulpgc.chess.architecture.ports.in.FindMatchByIdUseCase;
import software.ulpgc.chess.architecture.ports.out.RoomRepository;

import java.io.IOException;
import java.util.NoSuchElementException;

/** Retrieves a registered game from its identifier. */
public final class FindMatchByIdService implements FindMatchByIdUseCase {
    private final RoomRepository roomRepository;

    public FindMatchByIdService(RoomRepository roomRepository) {
        this.roomRepository = roomRepository;
    }

    @Override
    public ChessGame findMatchById(String matchId) throws IOException {
        return roomRepository.findAll().stream()
                .map(StoredRoom::game)
                .filter(game -> game.id().equals(matchId))
                .findFirst()
                .orElseThrow(() -> new NoSuchElementException("No existe la partida."));
    }
}
