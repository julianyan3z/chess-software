package software.ulpgc.chess.architecture.ports.out;

import java.io.IOException;
import java.time.Instant;
import java.util.Optional;

/** Stores active login sessions, identified by the hash of their token. */
public interface PlayerSessionRepository {
    void saveSession(String sessionTokenHash, String userId, Instant expiresAt) throws IOException;

    Optional<String> findUserIdOfActiveSession(String sessionTokenHash, Instant currentInstant) throws IOException;
}
