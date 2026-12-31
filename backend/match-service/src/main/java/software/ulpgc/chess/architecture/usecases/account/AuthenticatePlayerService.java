package software.ulpgc.chess.architecture.usecases.account;

import software.ulpgc.chess.architecture.model.AuthenticatedPlayer;
import software.ulpgc.chess.architecture.model.PlayerProfile;
import software.ulpgc.chess.architecture.model.UserAccount;
import software.ulpgc.chess.architecture.ports.in.AuthenticatePlayerUseCase;
import software.ulpgc.chess.architecture.ports.out.AuthRepository;
import software.ulpgc.chess.architecture.ports.out.PlayerRepository;
import software.ulpgc.chess.architecture.ports.out.SessionTokenGenerator;

import java.io.IOException;
import java.time.Instant;

/** Resolves the player identity behind a session token. */
public final class AuthenticatePlayerService implements AuthenticatePlayerUseCase {
    private final AuthRepository authRepository;
    private final PlayerRepository playerRepository;
    private final SessionTokenGenerator sessionTokenGenerator;

    public AuthenticatePlayerService(AuthRepository authRepository, PlayerRepository playerRepository,
                                     SessionTokenGenerator sessionTokenGenerator) {
        this.authRepository = authRepository;
        this.playerRepository = playerRepository;
        this.sessionTokenGenerator = sessionTokenGenerator;
    }

    @Override
    public AuthenticatedPlayer authenticatePlayer(String sessionToken) throws IOException {
        if (sessionToken == null || sessionToken.isBlank()) {
            throw new IllegalArgumentException("Inicia sesión para continuar.");
        }
        String userId = findUserIdOfSession(sessionToken);
        UserAccount userAccount = authRepository.findUserById(userId)
                .orElseThrow(AuthenticatePlayerService::createMissingAccountException);
        PlayerProfile playerProfile = playerRepository.findByUserId(userId)
                .orElseThrow(AuthenticatePlayerService::createMissingAccountException);
        return new AuthenticatedPlayer(userId, userAccount.username(), playerProfile.nickname());
    }

    private String findUserIdOfSession(String sessionToken) throws IOException {
        String sessionTokenHash = sessionTokenGenerator.hashSessionToken(sessionToken);
        return authRepository.findUserIdBySession(sessionTokenHash, Instant.now())
                .orElseThrow(() -> new IllegalArgumentException(
                        "La sesión ha caducado. Vuelve a iniciar sesión."));
    }

    private static IllegalArgumentException createMissingAccountException() {
        return new IllegalArgumentException("Usuario o contraseña incorrectos.");
    }
}
