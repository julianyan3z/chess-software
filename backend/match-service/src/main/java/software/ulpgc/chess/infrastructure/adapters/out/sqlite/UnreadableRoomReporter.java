package software.ulpgc.chess.infrastructure.adapters.out.sqlite;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/** Warns about each unreadable room only once, because the room list is requested very often. */
final class UnreadableRoomReporter {
    private static final System.Logger LOGGER = System.getLogger(UnreadableRoomReporter.class.getName());
    private final Set<String> reportedMessages = ConcurrentHashMap.newKeySet();

    void reportOnce(UnreadableRoomException exception) {
        if (reportedMessages.add(exception.getMessage())) {
            LOGGER.log(System.Logger.Level.WARNING, "{0} No se mostrará en la lista de salas.",
                    exception.getMessage());
        }
    }
}
