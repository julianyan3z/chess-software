package software.ulpgc.chess.architecture.usecases.account;

import software.ulpgc.chess.architecture.model.AuthenticatedPlayer;
import software.ulpgc.chess.architecture.model.PlayerProfile;
import software.ulpgc.chess.architecture.model.UserAccount;
import software.ulpgc.chess.architecture.ports.in.AuthenticatePlayerUseCase;
import software.ulpgc.chess.architecture.ports.in.InvalidSessionException;
import software.ulpgc.chess.architecture.ports.out.PlayerProfileRepository;
import software.ulpgc.chess.architecture.ports.out.PlayerSessionRepository;
import software.ulpgc.chess.architecture.ports.out.SessionTokenGenerator;
import software.ulpgc.chess.architecture.ports.out.UserAccountRepository;

import java.io.IOException;
import java.time.Instant;

/** Resolves the player identity behind a session token. */
public final class AuthenticatePlayerService implements AuthenticatePlayerUseCase {
    private final PlayerSessionRepository playerSessionRepository;
    private final UserAccountRepository userAccountRepository;
    private final PlayerProfileRepository playerProfileRepository;
    private final SessionTokenGenerator sessionTokenGenerator;

    public AuthenticatePlayerService(PlayerSessionRepository playerSessionRepository,
                                     UserAccountRepository userAccountRepository,
                                     PlayerProfileRepository playerProfileRepository,
                                     SessionTokenGenerator sessionTokenGenerator) {
        this.playerSessionRepository = playerSessionRepository;
        this.userAccountRepository = userAccountRepository;
        this.playerProfileRepository = playerProfileRepository;
        this.sessionTokenGenerator = sessionTokenGenerator;
    }

    @Override
    public AuthenticatedPlayer authenticatePlayer(String sessionToken) throws IOException {
        if (sessionToken == null || sessionToken.isBlank()) {
            throw new InvalidSessionException("Inicia sesión para continuar.");
        }
        String userId = findUserIdOfSession(sessionToken);
        UserAccount userAccount = userAccountRepository.findByUserId(userId)
                .orElseThrow(AuthenticatePlayerService::createMissingAccountException);
        PlayerProfile playerProfile = playerProfileRepository.findByUserId(userId)
                .orElseThrow(AuthenticatePlayerService::createMissingAccountException);
        return new AuthenticatedPlayer(userId, userAccount.username(), playerProfile.nickname());
    }

    private String findUserIdOfSession(String sessionToken) throws IOException {
        String sessionTokenHash = sessionTokenGenerator.hashSessionToken(sessionToken);
        return playerSessionRepository.findUserIdOfActiveSession(sessionTokenHash, Instant.now())
                .orElseThrow(() -> new InvalidSessionException(
                        "La sesión ha caducado. Vuelve a iniciar sesión."));
    }

    private static InvalidSessionException createMissingAccountException() {
        return new InvalidSessionException("La cuenta de esta sesión ya no existe.");
    }
}
