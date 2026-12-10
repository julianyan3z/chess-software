package software.ulpgc.chess.infrastructure.dialect;

/** SQLite-specific table definitions and statements used by the persistence adapters. */
public final class SqliteDialect {
    public String createRoomsTable() { return """
            CREATE TABLE IF NOT EXISTS chess_rooms (
                room_code TEXT PRIMARY KEY, game_id TEXT NOT NULL UNIQUE,
                white_player TEXT NOT NULL, black_player TEXT, created_at TEXT NOT NULL,
                moves TEXT NOT NULL DEFAULT '', time_control_minutes INTEGER NOT NULL DEFAULT 10,
                bot_game INTEGER NOT NULL DEFAULT 0, white_millis INTEGER NOT NULL DEFAULT 600000,
                black_millis INTEGER NOT NULL DEFAULT 600000, clock_started_at TEXT,
                revision INTEGER NOT NULL DEFAULT 0)
            """; }
    public String roomColumns() { return "room_code, game_id, white_player, black_player, created_at, moves, time_control_minutes, bot_game, white_millis, black_millis, clock_started_at, revision"; }
    public String findRoomByCode() { return "SELECT "+roomColumns()+" FROM chess_rooms WHERE room_code = ?"; }
    public String findAllRooms() { return "SELECT "+roomColumns()+" FROM chess_rooms ORDER BY created_at DESC"; }
    public String insertRoom() { return "INSERT INTO chess_rooms (room_code,game_id,white_player,black_player,created_at,moves,time_control_minutes,bot_game,white_millis,black_millis,clock_started_at,revision) VALUES (?,?,?,?,?,?,?,?,?,?,?,0)"; }
    public String updateRoom() { return "UPDATE chess_rooms SET white_player=?,black_player=?,created_at=?,moves=?,time_control_minutes=?,bot_game=?,white_millis=?,black_millis=?,clock_started_at=?,revision=revision+1 WHERE room_code=? AND revision=?"; }

    public String createUsersTable() { return "CREATE TABLE IF NOT EXISTS users(user_id TEXT PRIMARY KEY, username TEXT NOT NULL UNIQUE COLLATE NOCASE, password_salt TEXT NOT NULL, password_hash TEXT NOT NULL)"; }
    public String createSessionsTable() { return "CREATE TABLE IF NOT EXISTS sessions(token_hash TEXT PRIMARY KEY, user_id TEXT NOT NULL, expires_at TEXT NOT NULL)"; }
    public String createPlayerProfilesTable() { return "CREATE TABLE IF NOT EXISTS player_profiles(user_id TEXT PRIMARY KEY, nickname TEXT NOT NULL, wins INTEGER NOT NULL DEFAULT 0, losses INTEGER NOT NULL DEFAULT 0, draws INTEGER NOT NULL DEFAULT 0)"; }
    public String findUserByUsername() { return "SELECT user_id, username, password_salt, password_hash FROM users WHERE lower(username)=lower(?)"; }
    public String findUserById() { return "SELECT user_id, username, password_salt, password_hash FROM users WHERE user_id=?"; }
    public String insertUser() { return "INSERT INTO users(user_id,username,password_salt,password_hash) VALUES(?,?,?,?)"; }
    public String saveSession() { return "INSERT OR REPLACE INTO sessions(token_hash,user_id,expires_at) VALUES(?,?,?)"; }
    public String findSessionUser() { return "SELECT user_id FROM sessions WHERE token_hash=? AND expires_at>?"; }
    public String deleteSession() { return "DELETE FROM sessions WHERE token_hash=?"; }
    public String insertPlayerProfile() { return "INSERT INTO player_profiles(user_id,nickname) VALUES(?,?)"; }
    public String findPlayerProfile() { return "SELECT user_id,nickname,wins,losses,draws FROM player_profiles WHERE user_id=?"; }
}
