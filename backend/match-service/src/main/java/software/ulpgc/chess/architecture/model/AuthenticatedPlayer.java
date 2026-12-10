package software.ulpgc.chess.architecture.model;

/** Player identity resolved from a valid login session. */
public record AuthenticatedPlayer(String userId, String username, String nickname) {
}
