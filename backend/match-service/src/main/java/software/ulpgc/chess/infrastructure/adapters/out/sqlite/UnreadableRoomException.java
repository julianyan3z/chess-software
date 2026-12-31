package software.ulpgc.chess.infrastructure.adapters.out.sqlite;

import java.sql.SQLException;

/** Reports a stored room whose data cannot be converted to a valid game. */
final class UnreadableRoomException extends SQLException {
    UnreadableRoomException(String roomCode, RuntimeException cause) {
        super("La sala guardada " + roomCode + " contiene datos inválidos.", cause);
    }
}
