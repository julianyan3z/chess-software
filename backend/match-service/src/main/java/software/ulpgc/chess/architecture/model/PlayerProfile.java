package software.ulpgc.chess.architecture.model;

/** Public player information kept separate from login credentials. */
public record PlayerProfile(String userId, String nickname, int wonGames, int lostGames, int drawnGames) {
}
