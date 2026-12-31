package software.ulpgc.chess.architecture.usecases.account;

import software.ulpgc.chess.architecture.model.AuthenticatedPlayer;
import software.ulpgc.chess.architecture.model.LoginSession;
import software.ulpgc.chess.architecture.ports.out.AuthRepository;
import software.ulpgc.chess.architecture.ports.out.SessionTokenGenerator;

import java.io.IOException;
import java.time.Duration;
import java.time.Instant;

/** Opens a session and stores only the hash of its token. */
public final class PlayerSessionCreator {
    private static final Duration SESSION_DURATION = Duration.ofDays(7);
    private final AuthRepository authRepository;
    private final SessionTokenGenerator sessionTokenGenerator;

    public PlayerSessionCreator(AuthRepository authRepository,
                                SessionTokenGenerator sessionTokenGenerator) {
        this.authRepository = authRepository;
        this.sessionTokenGenerator = sessionTokenGenerator;
    }

    LoginSession createSessionFor(AuthenticatedPlayer player) throws IOException {
        String sessionToken = sessionTokenGenerator.generateSessionToken();
        String sessionTokenHash = sessionTokenGenerator.hashSessionToken(sessionToken);
        Instant expiresAt = Instant.now().plus(SESSION_DURATION);
        authRepository.saveSession(sessionTokenHash, player.userId(), expiresAt);
        return new LoginSession(sessionToken, player);
    }
}
