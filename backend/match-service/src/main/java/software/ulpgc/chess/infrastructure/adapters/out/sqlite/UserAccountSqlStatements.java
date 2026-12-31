package software.ulpgc.chess.infrastructure.adapters.out.sqlite;

/** SQL statements for the accounts table. */
final class UserAccountSqlStatements {
    static final String CREATE_TABLE = """
            CREATE TABLE IF NOT EXISTS users (
                user_id TEXT PRIMARY KEY,
                username TEXT NOT NULL UNIQUE COLLATE NOCASE,
                password_salt TEXT NOT NULL,
                password_hash TEXT NOT NULL)
            """;
    static final String FIND_BY_USERNAME = """
            SELECT user_id, username, password_salt, password_hash
            FROM users WHERE lower(username) = lower(?)
            """;
    static final String FIND_BY_USER_ID = """
            SELECT user_id, username, password_salt, password_hash
            FROM users WHERE user_id = ?
            """;
    static final String INSERT = """
            INSERT INTO users (user_id, username, password_salt, password_hash)
            VALUES (?, ?, ?, ?)
            """;

    private UserAccountSqlStatements() {
    }
}
