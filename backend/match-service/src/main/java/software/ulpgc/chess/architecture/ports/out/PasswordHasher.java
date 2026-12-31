package software.ulpgc.chess.architecture.ports.out;

import software.ulpgc.chess.architecture.model.HashedPassword;

/** Protects passwords before they are stored. */
public interface PasswordHasher {
    HashedPassword hashPassword(String plainPassword);

    boolean matchesPassword(String plainPassword, HashedPassword hashedPassword);
}
