package software.ulpgc.chess.infrastructure.adapters.out.sqlite;

/** SQL statements for the player profiles table. */
final class PlayerProfileSqlStatements {
    static final String CREATE_TABLE = """
            CREATE TABLE IF NOT EXISTS player_profiles (
                user_id TEXT PRIMARY KEY,
                nickname TEXT NOT NULL,
                wins INTEGER NOT NULL DEFAULT 0,
                losses INTEGER NOT NULL DEFAULT 0,
                draws INTEGER NOT NULL DEFAULT 0)
            """;
    static final String INSERT = "INSERT INTO player_profiles (user_id, nickname) VALUES (?, ?)";
    static final String FIND_BY_USER_ID = """
            SELECT user_id, nickname, wins, losses, draws
            FROM player_profiles WHERE user_id = ?
            """;

    private PlayerProfileSqlStatements() {
    }
}
