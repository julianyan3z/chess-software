package software.ulpgc.chess.architecture.usecases.room;

import java.util.List;

/** Checks that a room uses one of the available time controls. */
final class TimeControlValidator {
    private static final List<Integer> AVAILABLE_TIME_CONTROLS_IN_MINUTES = List.of(3, 5, 10, 30);

    void validateTimeControl(int timeControlMinutes) {
        if (!AVAILABLE_TIME_CONTROLS_IN_MINUTES.contains(timeControlMinutes)) {
            throw new IllegalArgumentException("Elige un control de 3, 5, 10 o 30 minutos.");
        }
    }
}
