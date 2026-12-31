package software.ulpgc.chess.architecture.model;

/** Session token returned after registration or login. */
public record LoginSession(String sessionToken, AuthenticatedPlayer player) {
}
