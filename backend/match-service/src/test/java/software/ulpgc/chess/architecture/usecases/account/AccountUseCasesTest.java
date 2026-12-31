package software.ulpgc.chess.architecture.usecases.account;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.HashedPassword;
import software.ulpgc.chess.architecture.model.LoginSession;
import software.ulpgc.chess.architecture.ports.in.InvalidSessionException;
import software.ulpgc.chess.architecture.ports.out.PasswordHasher;
import software.ulpgc.chess.architecture.ports.out.SessionTokenGenerator;

import java.io.IOException;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AccountUseCasesTest {
    private static final String USERNAME = "player_one";
    private static final String PASSWORD = "example-password";

    private final InMemoryUserAccountRepository userAccountRepository = new InMemoryUserAccountRepository();
    private final InMemoryPlayerSessionRepository playerSessionRepository = new InMemoryPlayerSessionRepository();
    private final InMemoryPlayerProfileRepository playerProfileRepository = new InMemoryPlayerProfileRepository();
    private final PasswordHasher passwordHasher = new ReversingPasswordHasher();
    private final SessionTokenGenerator sessionTokenGenerator = new SequentialSessionTokenGenerator();
    private final PlayerSessionCreator playerSessionCreator =
            new PlayerSessionCreator(playerSessionRepository, sessionTokenGenerator);
    private final RegisterPlayerService registerPlayerService = new RegisterPlayerService(
            userAccountRepository, playerProfileRepository, passwordHasher, playerSessionCreator);
    private final LoginPlayerService loginPlayerService = new LoginPlayerService(
            userAccountRepository, playerProfileRepository, passwordHasher, playerSessionCreator);
    private final AuthenticatePlayerService authenticatePlayerService = new AuthenticatePlayerService(
            playerSessionRepository, userAccountRepository, playerProfileRepository, sessionTokenGenerator);

    @Test
    void registeredPlayerIsAuthenticatedWithTheReceivedToken() throws IOException {
        LoginSession loginSession = registerPlayerService.registerPlayer(" " + USERNAME + " ", PASSWORD);

        assertEquals(loginSession.player(),
                authenticatePlayerService.authenticatePlayer(loginSession.sessionToken()));
        assertEquals(USERNAME, loginSession.player().username());
    }

    @Test
    void registeredPlayerCanLogInAgain() throws IOException {
        LoginSession registrationSession = registerPlayerService.registerPlayer(USERNAME, PASSWORD);

        LoginSession loginSession = loginPlayerService.loginPlayer(USERNAME, PASSWORD);

        assertEquals(registrationSession.player(), loginSession.player());
    }

    @Test
    void rejectsRepeatedUsernames() throws IOException {
        registerPlayerService.registerPlayer(USERNAME, PASSWORD);

        assertThrows(IllegalArgumentException.class,
                () -> registerPlayerService.registerPlayer(USERNAME.toUpperCase(), PASSWORD));
    }

    @Test
    void rejectsInvalidRegistrationData() {
        assertThrows(IllegalArgumentException.class, () -> registerPlayerService.registerPlayer("no", PASSWORD));
        assertThrows(IllegalArgumentException.class, () -> registerPlayerService.registerPlayer(null, PASSWORD));
        assertThrows(IllegalArgumentException.class, () -> registerPlayerService.registerPlayer(USERNAME, "short"));
        assertThrows(IllegalArgumentException.class, () -> registerPlayerService.registerPlayer(USERNAME, null));
    }

    @Test
    void rejectsWrongCredentials() throws IOException {
        registerPlayerService.registerPlayer(USERNAME, PASSWORD);

        assertThrows(IllegalArgumentException.class,
                () -> loginPlayerService.loginPlayer(USERNAME, "another-password"));
        assertThrows(IllegalArgumentException.class, () -> loginPlayerService.loginPlayer("unknown", PASSWORD));
        assertThrows(IllegalArgumentException.class, () -> loginPlayerService.loginPlayer(null, null));
    }

    @Test
    void rejectsMissingUnknownAndExpiredTokens() throws IOException {
        LoginSession loginSession = registerPlayerService.registerPlayer(USERNAME, PASSWORD);
        String expiredToken = "expired-token";
        playerSessionRepository.saveSession(sessionTokenGenerator.hashSessionToken(expiredToken),
                loginSession.player().userId(), Instant.now().minusSeconds(1));

        assertThrows(InvalidSessionException.class, () -> authenticatePlayerService.authenticatePlayer(null));
        assertThrows(InvalidSessionException.class, () -> authenticatePlayerService.authenticatePlayer("unknown"));
        assertThrows(InvalidSessionException.class,
                () -> authenticatePlayerService.authenticatePlayer(expiredToken));
    }

    /** Fast replacement for the real password protection. */
    private static final class ReversingPasswordHasher implements PasswordHasher {
        @Override
        public HashedPassword hashPassword(String plainPassword) {
            return new HashedPassword("test-salt", new StringBuilder(plainPassword).reverse().toString());
        }

        @Override
        public boolean matchesPassword(String plainPassword, HashedPassword hashedPassword) {
            return hashPassword(plainPassword).equals(hashedPassword);
        }
    }

    /** Produces predictable session tokens. */
    private static final class SequentialSessionTokenGenerator implements SessionTokenGenerator {
        private int generatedTokenCount;

        @Override
        public String generateSessionToken() {
            generatedTokenCount++;
            return "session-token-" + generatedTokenCount;
        }

        @Override
        public String hashSessionToken(String sessionToken) {
            return "hash-of-" + sessionToken;
        }
    }
}
