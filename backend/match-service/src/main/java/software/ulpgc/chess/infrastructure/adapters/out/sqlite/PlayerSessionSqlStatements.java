package software.ulpgc.chess.infrastructure.adapters.out.sqlite;

/** SQL statements for the login sessions table. */
final class PlayerSessionSqlStatements {
    static final String CREATE_TABLE = """
            CREATE TABLE IF NOT EXISTS sessions (
                token_hash TEXT PRIMARY KEY,
                user_id TEXT NOT NULL,
                expires_at TEXT NOT NULL)
            """;
    static final String SAVE = """
            INSERT OR REPLACE INTO sessions (token_hash, user_id, expires_at)
            VALUES (?, ?, ?)
            """;
    static final String FIND_ACTIVE_SESSION_USER = """
            SELECT user_id FROM sessions WHERE token_hash = ? AND expires_at > ?
            """;

    private PlayerSessionSqlStatements() {
    }
}
