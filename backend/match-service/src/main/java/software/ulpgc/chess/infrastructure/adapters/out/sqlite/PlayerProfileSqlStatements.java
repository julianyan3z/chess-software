package software.ulpgc.chess.infrastructure.adapters.out.sqlite;

/** SQL statements for the player profiles table. */
final class PlayerProfileSqlStatements {
    static final String CREATE_TABLE = """
            CREATE TABLE IF NOT EXISTS player_profiles (
                user_id TEXT PRIMARY KEY,
                nickname TEXT NOT NULL)
            """;
    static final String INSERT = "INSERT INTO player_profiles (user_id, nickname) VALUES (?, ?)";
    static final String FIND_BY_USER_ID = """
            SELECT user_id, nickname
            FROM player_profiles WHERE user_id = ?
            """;

    private PlayerProfileSqlStatements() {
    }
}
