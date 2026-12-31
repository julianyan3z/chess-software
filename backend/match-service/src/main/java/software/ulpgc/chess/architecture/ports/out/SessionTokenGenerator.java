package software.ulpgc.chess.architecture.ports.out;

/** Creates session tokens and calculates the hash that can be stored safely. */
public interface SessionTokenGenerator {
    String generateSessionToken();

    String hashSessionToken(String sessionToken);
}
