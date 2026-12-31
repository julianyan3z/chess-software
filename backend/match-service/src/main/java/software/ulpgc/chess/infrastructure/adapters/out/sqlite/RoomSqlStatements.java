package software.ulpgc.chess.infrastructure.adapters.out.sqlite;

/** SQL statements for the chess rooms table. */
final class RoomSqlStatements {
    static final String CREATE_TABLE = """
            CREATE TABLE IF NOT EXISTS chess_rooms (
                room_code TEXT PRIMARY KEY,
                game_id TEXT NOT NULL UNIQUE,
                white_player TEXT NOT NULL,
                black_player TEXT,
                created_at TEXT NOT NULL,
                moves TEXT NOT NULL DEFAULT '',
                time_control_minutes INTEGER NOT NULL DEFAULT 10,
                bot_game INTEGER NOT NULL DEFAULT 0,
                white_millis INTEGER NOT NULL DEFAULT 600000,
                black_millis INTEGER NOT NULL DEFAULT 600000,
                clock_started_at TEXT,
                revision INTEGER NOT NULL DEFAULT 0)
            """;
    private static final String SELECT_ROOMS = """
            SELECT room_code, game_id, white_player, black_player, created_at, moves,
                   time_control_minutes, bot_game, white_millis, black_millis, clock_started_at, revision
            FROM chess_rooms
            """;
    static final String FIND_BY_CODE = SELECT_ROOMS + "WHERE room_code = ?";
    static final String FIND_ALL = SELECT_ROOMS + "ORDER BY created_at DESC";
    static final String INSERT = """
            INSERT INTO chess_rooms (room_code, game_id, white_player, black_player, created_at, moves,
                time_control_minutes, bot_game, white_millis, black_millis, clock_started_at, revision)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 0)
            """;
    /** Updates the room only when nobody has changed it since it was read. */
    static final String UPDATE_EXPECTED_REVISION = """
            UPDATE chess_rooms
            SET black_player = ?, moves = ?, white_millis = ?, black_millis = ?, clock_started_at = ?,
                revision = revision + 1
            WHERE room_code = ? AND revision = ?
            """;

    private RoomSqlStatements() {
    }
}
