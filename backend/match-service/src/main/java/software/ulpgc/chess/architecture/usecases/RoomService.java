package software.ulpgc.chess.architecture.usecases;

import software.ulpgc.chess.architecture.domain.ChessGame;
import software.ulpgc.chess.architecture.model.StoredRoom;
import software.ulpgc.chess.architecture.ports.in.RoomUseCases;
import software.ulpgc.chess.architecture.ports.out.RoomRepository;

import java.io.IOException;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.UUID;

/** Handles the actions a player can perform in a chess room. */
public final class RoomService implements RoomUseCases {
    private static final long BOT_THINKING_MILLIS = 350;
    private final RoomRepository repository;

    public RoomService(RoomRepository repository) {
        this.repository = repository;
    }

    @Override
    public ChessGame createRoom(String playerName) throws IOException {
        return createRoom(playerName,10,false);
    }

    @Override
    public ChessGame createRoom(String playerName,int timeControlMinutes,boolean botGame) throws IOException {
        if(!List.of(3,5,10,30).contains(timeControlMinutes)) throw new IllegalArgumentException("Elige un control de 3, 5, 10 o 30 minutos.");
        String cleanName = cleanPlayerName(playerName);
        String roomCode = createUniqueRoomCode();
        String gameId = UUID.randomUUID().toString();
        ChessGame game = new ChessGame(gameId, roomCode, cleanName, botGame?"Chess Bot":null, Instant.now(),timeControlMinutes,botGame);
        return repository.insert(game).game();
    }

    @Override
    public ChessGame joinRoom(String roomCode, String playerName) throws IOException {
        StoredRoom storedRoom = findStoredRoom(roomCode);
        ChessGame game = storedRoom.game();
        game.join(cleanPlayerName(playerName));
        return repository.update(game, storedRoom.revision()).game();
    }

    @Override
    public ChessGame playMove(String roomCode, String playerName,
                              String from, String to) throws IOException {
        StoredRoom storedRoom = findStoredRoom(roomCode);
        ChessGame game = storedRoom.game();
        game.move(cleanPlayerName(playerName), from, to);
        if (game.botGame() && "ACTIVE".equals(game.status())) {
            try {
                Thread.sleep(BOT_THINKING_MILLIS);
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                throw new IOException("Se interrumpió el turno del bot.", exception);
            }
        }
        game.playBotMove();
        return repository.update(game, storedRoom.revision()).game();
    }

    @Override
    public ChessGame getRoom(String roomCode) throws IOException {
        return findStoredRoom(roomCode).game();
    }

    @Override
    public List<ChessGame> listRooms() throws IOException {
        return repository.findAll().stream()
                .map(StoredRoom::game)
                .toList();
    }

    private String createUniqueRoomCode() throws IOException {
        String roomCode;
        do {
            roomCode = UUID.randomUUID().toString().substring(0, 6).toUpperCase(Locale.ROOT);
        } while (repository.findByCode(roomCode).isPresent());
        return roomCode;
    }

    private StoredRoom findStoredRoom(String roomCode) throws IOException {
        String normalizedCode = roomCode == null ? "" : roomCode.toUpperCase(Locale.ROOT);
        Optional<StoredRoom> room = repository.findByCode(normalizedCode);
        return room.orElseThrow(() -> new NoSuchElementException("No existe la sala " + roomCode + "."));
    }

    private static String cleanPlayerName(String playerName) {
        if (playerName == null) {
            throw invalidPlayerName();
        }

        String cleanName = playerName.trim();
        if (cleanName.isEmpty() || cleanName.length() > 24) {
            throw invalidPlayerName();
        }
        return cleanName;
    }

    private static IllegalArgumentException invalidPlayerName() {
        return new IllegalArgumentException("El nombre es obligatorio y debe tener hasta 24 caracteres.");
    }
}
