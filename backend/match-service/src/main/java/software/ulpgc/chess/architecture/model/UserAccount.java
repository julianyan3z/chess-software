package software.ulpgc.chess.architecture.model;

/** Login details stored by the authentication database. */
public record UserAccount(String userId, String username, HashedPassword hashedPassword) {
}
