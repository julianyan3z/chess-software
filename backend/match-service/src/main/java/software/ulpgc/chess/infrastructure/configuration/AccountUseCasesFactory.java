package software.ulpgc.chess.infrastructure.configuration;

import software.ulpgc.chess.architecture.ports.in.AccountUseCases;
import software.ulpgc.chess.architecture.ports.out.PasswordHasher;
import software.ulpgc.chess.architecture.ports.out.PlayerProfileRepository;
import software.ulpgc.chess.architecture.ports.out.PlayerSessionRepository;
import software.ulpgc.chess.architecture.ports.out.SessionTokenGenerator;
import software.ulpgc.chess.architecture.ports.out.UserAccountRepository;
import software.ulpgc.chess.architecture.usecases.account.AuthenticatePlayerService;
import software.ulpgc.chess.architecture.usecases.account.LoginPlayerService;
import software.ulpgc.chess.architecture.usecases.account.PlayerSessionCreator;
import software.ulpgc.chess.architecture.usecases.account.RegisterPlayerService;
import software.ulpgc.chess.infrastructure.adapters.out.security.Pbkdf2PasswordHasher;
import software.ulpgc.chess.infrastructure.adapters.out.security.SecureRandomSessionTokenGenerator;
import software.ulpgc.chess.infrastructure.adapters.out.sqlite.SqliteConnectionFactory;
import software.ulpgc.chess.infrastructure.adapters.out.sqlite.SqlitePlayerProfileRepository;
import software.ulpgc.chess.infrastructure.adapters.out.sqlite.SqlitePlayerSessionRepository;
import software.ulpgc.chess.infrastructure.adapters.out.sqlite.SqliteUserAccountRepository;

import java.io.IOException;

/** Connects the account use cases with their SQLite and security adapters. */
final class AccountUseCasesFactory {
    AccountUseCases createAccountUseCases(ServerConfiguration configuration) throws IOException {
        SqliteConnectionFactory authDatabase = new SqliteConnectionFactory(configuration.authDatabaseFile());
        SqliteConnectionFactory playerDatabase = new SqliteConnectionFactory(configuration.playerDatabaseFile());
        UserAccountRepository userAccountRepository = new SqliteUserAccountRepository(authDatabase);
        PlayerSessionRepository playerSessionRepository = new SqlitePlayerSessionRepository(authDatabase);
        PlayerProfileRepository playerProfileRepository = new SqlitePlayerProfileRepository(playerDatabase);
        PasswordHasher passwordHasher = new Pbkdf2PasswordHasher();
        SessionTokenGenerator sessionTokenGenerator = new SecureRandomSessionTokenGenerator();
        PlayerSessionCreator playerSessionCreator =
                new PlayerSessionCreator(playerSessionRepository, sessionTokenGenerator);

        return new AccountUseCases(
                new RegisterPlayerService(
                        userAccountRepository, playerProfileRepository, passwordHasher, playerSessionCreator),
                new LoginPlayerService(
                        userAccountRepository, playerProfileRepository, passwordHasher, playerSessionCreator),
                new AuthenticatePlayerService(playerSessionRepository, userAccountRepository,
                        playerProfileRepository, sessionTokenGenerator));
    }
}
