package software.ulpgc.chess.architecture.usecases.account;

/** Checks the format of the credentials chosen for a new account. */
final class AccountCredentialsValidator {
    private static final String VALID_USERNAME_PATTERN = "[A-Za-z0-9_]{3,24}";
    private static final int MINIMUM_PASSWORD_LENGTH = 8;
    private static final int MAXIMUM_PASSWORD_LENGTH = 128;

    String validateAndCleanUsername(String username) {
        String cleanUsername = username == null ? "" : username.trim();
        if (!cleanUsername.matches(VALID_USERNAME_PATTERN)) {
            throw new IllegalArgumentException(
                    "El usuario debe tener entre 3 y 24 letras, números o guiones bajos.");
        }
        return cleanUsername;
    }

    void validatePassword(String password) {
        if (password == null || password.length() < MINIMUM_PASSWORD_LENGTH
                || password.length() > MAXIMUM_PASSWORD_LENGTH) {
            throw new IllegalArgumentException("La contraseña debe tener entre 8 y 128 caracteres.");
        }
    }
}
