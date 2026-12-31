package software.ulpgc.chess.architecture.usecases.account;

import software.ulpgc.chess.architecture.model.AuthenticatedPlayer;
import software.ulpgc.chess.architecture.model.LoginSession;
import software.ulpgc.chess.architecture.model.PlayerProfile;
import software.ulpgc.chess.architecture.model.UserAccount;
import software.ulpgc.chess.architecture.ports.in.LoginPlayerUseCase;
import software.ulpgc.chess.architecture.ports.out.PasswordHasher;
import software.ulpgc.chess.architecture.ports.out.PlayerProfileRepository;
import software.ulpgc.chess.architecture.ports.out.UserAccountRepository;

import java.io.IOException;

/** Checks the credentials of a player and opens a new session. */
public final class LoginPlayerService implements LoginPlayerUseCase {
    private final UserAccountRepository userAccountRepository;
    private final PlayerProfileRepository playerProfileRepository;
    private final PasswordHasher passwordHasher;
    private final PlayerSessionCreator playerSessionCreator;

    public LoginPlayerService(UserAccountRepository userAccountRepository,
                              PlayerProfileRepository playerProfileRepository,
                              PasswordHasher passwordHasher, PlayerSessionCreator playerSessionCreator) {
        this.userAccountRepository = userAccountRepository;
        this.playerProfileRepository = playerProfileRepository;
        this.passwordHasher = passwordHasher;
        this.playerSessionCreator = playerSessionCreator;
    }

    @Override
    public LoginSession loginPlayer(String username, String password) throws IOException {
        UserAccount userAccount = findAccountWithCredentials(username, password);
        PlayerProfile playerProfile = playerProfileRepository.findByUserId(userAccount.userId())
                .orElseThrow(() -> new IllegalStateException("El perfil del usuario no existe."));
        return playerSessionCreator.createSessionFor(new AuthenticatedPlayer(
                userAccount.userId(), userAccount.username(), playerProfile.nickname()));
    }

    private UserAccount findAccountWithCredentials(String username, String password) throws IOException {
        if (username == null || password == null) {
            throw createInvalidCredentialsException();
        }
        return userAccountRepository.findByUsername(username.trim())
                .filter(userAccount -> passwordHasher.matchesPassword(password, userAccount.hashedPassword()))
                .orElseThrow(LoginPlayerService::createInvalidCredentialsException);
    }

    private static IllegalArgumentException createInvalidCredentialsException() {
        return new IllegalArgumentException("Usuario o contraseña incorrectos.");
    }
}
