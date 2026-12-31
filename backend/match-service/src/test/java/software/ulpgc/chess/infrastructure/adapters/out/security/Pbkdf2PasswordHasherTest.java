package software.ulpgc.chess.infrastructure.adapters.out.security;

import org.junit.jupiter.api.Test;
import software.ulpgc.chess.architecture.model.HashedPassword;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class Pbkdf2PasswordHasherTest {
    private static final String PASSWORD = "example-password";
    private final Pbkdf2PasswordHasher passwordHasher = new Pbkdf2PasswordHasher();

    @Test
    void recognizesOnlyTheOriginalPassword() {
        HashedPassword hashedPassword = passwordHasher.hashPassword(PASSWORD);

        assertTrue(passwordHasher.matchesPassword(PASSWORD, hashedPassword));
        assertFalse(passwordHasher.matchesPassword("another-password", hashedPassword));
    }

    @Test
    void usesDifferentSaltForEachPassword() {
        assertNotEquals(passwordHasher.hashPassword(PASSWORD), passwordHasher.hashPassword(PASSWORD));
    }
}
