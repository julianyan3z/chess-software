package software.ulpgc.chess.architecture.model;

/** Login details stored by the authentication database. */
public record UserAccount(String id, String username, String passwordSalt, String passwordHash) {
}
