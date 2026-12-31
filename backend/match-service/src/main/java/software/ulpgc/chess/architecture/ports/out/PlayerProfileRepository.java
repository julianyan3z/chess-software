package software.ulpgc.chess.architecture.ports.out;

import software.ulpgc.chess.architecture.model.PlayerProfile;

import java.io.IOException;
import java.util.Optional;

/** Stores player names and match statistics separately from passwords. */
public interface PlayerProfileRepository {
    void createProfile(String userId, String nickname) throws IOException;

    Optional<PlayerProfile> findByUserId(String userId) throws IOException;
}
