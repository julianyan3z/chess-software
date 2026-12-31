package software.ulpgc.chess.architecture.usecases.room;

/** Checks and cleans the player name used inside a room. */
final class PlayerNameValidator {
    private static final int MAXIMUM_NAME_LENGTH = 24;

    String validateAndCleanName(String playerName) {
        String cleanName = playerName == null ? "" : playerName.trim();
        if (cleanName.isEmpty() || cleanName.length() > MAXIMUM_NAME_LENGTH) {
            throw new IllegalArgumentException(
                    "El nombre es obligatorio y debe tener hasta 24 caracteres.");
        }
        return cleanName;
    }
}
