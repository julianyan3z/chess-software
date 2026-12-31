package software.ulpgc.chess.architecture.usecases.account;

import software.ulpgc.chess.architecture.ports.out.PlayerSessionRepository;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/** Test double that keeps the login sessions in memory. */
final class InMemoryPlayerSessionRepository implements PlayerSessionRepository {
    private final Map<String, StoredSession> sessionsByTokenHash = new HashMap<>();

    @Override
    public void saveSession(String sessionTokenHash, String userId, Instant expiresAt) {
        sessionsByTokenHash.put(sessionTokenHash, new StoredSession(userId, expiresAt));
    }

    @Override
    public Optional<String> findUserIdOfActiveSession(String sessionTokenHash, Instant currentInstant) {
        return Optional.ofNullable(sessionsByTokenHash.get(sessionTokenHash))
                .filter(session -> session.expiresAt().isAfter(currentInstant))
                .map(StoredSession::userId);
    }

    private record StoredSession(String userId, Instant expiresAt) {
    }
}
