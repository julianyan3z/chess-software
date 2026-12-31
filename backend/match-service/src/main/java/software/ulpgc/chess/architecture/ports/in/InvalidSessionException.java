package software.ulpgc.chess.architecture.ports.in;

/** Reports that a request needs a player with a valid login session. */
public final class InvalidSessionException extends RuntimeException {
    public InvalidSessionException(String message) {
        super(message);
    }
}
