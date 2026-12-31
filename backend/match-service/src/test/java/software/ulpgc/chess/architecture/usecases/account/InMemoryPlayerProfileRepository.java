package software.ulpgc.chess.architecture.usecases.account;

import software.ulpgc.chess.architecture.model.PlayerProfile;
import software.ulpgc.chess.architecture.ports.out.PlayerProfileRepository;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/** Test double that keeps the player profiles in memory. */
final class InMemoryPlayerProfileRepository implements PlayerProfileRepository {
    private final Map<String, PlayerProfile> profilesByUserId = new HashMap<>();

    @Override
    public void createProfile(String userId, String nickname) {
        profilesByUserId.put(userId, new PlayerProfile(userId, nickname, 0, 0, 0));
    }

    @Override
    public Optional<PlayerProfile> findByUserId(String userId) {
        return Optional.ofNullable(profilesByUserId.get(userId));
    }
}
