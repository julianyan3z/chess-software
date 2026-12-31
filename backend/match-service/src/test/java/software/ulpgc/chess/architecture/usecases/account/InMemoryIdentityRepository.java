package software.ulpgc.chess.architecture.usecases.account;

import software.ulpgc.chess.architecture.model.PlayerProfile;
import software.ulpgc.chess.architecture.model.UserAccount;
import software.ulpgc.chess.architecture.ports.out.AuthRepository;
import software.ulpgc.chess.architecture.ports.out.PlayerRepository;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/** Test double that replaces the SQLite adapter without changing the use cases. */
final class InMemoryIdentityRepository implements AuthRepository, PlayerRepository {
    private final Map<String, UserAccount> accountsByUserId = new HashMap<>();
    private final Map<String, PlayerProfile> profilesByUserId = new HashMap<>();
    private final Map<String, String> userIdsByTokenHash = new HashMap<>();
    private final Map<String, Instant> expirationsByTokenHash = new HashMap<>();

    @Override
    public Optional<UserAccount> findUserByUsername(String username) {
        return accountsByUserId.values().stream()
                .filter(userAccount -> userAccount.username().equalsIgnoreCase(username))
                .findFirst();
    }

    @Override
    public Optional<UserAccount> findUserById(String userId) {
        return Optional.ofNullable(accountsByUserId.get(userId));
    }

    @Override
    public boolean usernameExists(String username) {
        return findUserByUsername(username).isPresent();
    }

    @Override
    public void saveUser(UserAccount userAccount) {
        accountsByUserId.put(userAccount.id(), userAccount);
    }

    @Override
    public void saveSession(String tokenHash, String userId, Instant expiresAt) {
        userIdsByTokenHash.put(tokenHash, userId);
        expirationsByTokenHash.put(tokenHash, expiresAt);
    }

    @Override
    public Optional<String> findUserIdBySession(String tokenHash, Instant currentInstant) {
        return Optional.ofNullable(userIdsByTokenHash.get(tokenHash))
                .filter(userId -> expirationsByTokenHash.get(tokenHash).isAfter(currentInstant));
    }

    @Override
    public void deleteSession(String tokenHash) {
        userIdsByTokenHash.remove(tokenHash);
        expirationsByTokenHash.remove(tokenHash);
    }

    @Override
    public void createProfile(String userId, String nickname) {
        profilesByUserId.put(userId, new PlayerProfile(userId, nickname, 0, 0, 0));
    }

    @Override
    public Optional<PlayerProfile> findByUserId(String userId) {
        return Optional.ofNullable(profilesByUserId.get(userId));
    }
}
