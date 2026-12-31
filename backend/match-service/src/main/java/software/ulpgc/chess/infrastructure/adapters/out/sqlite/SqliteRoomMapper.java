package software.ulpgc.chess.infrastructure.adapters.out.sqlite;

import software.ulpgc.chess.architecture.domain.ChessGame;
import software.ulpgc.chess.architecture.model.StoredRoom;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.util.Locale;

/** Maps chess rooms between the domain model and SQLite rows. */
final class SqliteRoomMapper {
    private static final String MOVE_SEPARATOR = ",";

    void bindNewRoom(PreparedStatement insertStatement, ChessGame game) throws SQLException {
        insertStatement.setString(1, normalizeRoomCode(game.code()));
        insertStatement.setString(2, game.id());
        insertStatement.setString(3, game.white());
        insertStatement.setString(4, game.black());
        insertStatement.setString(5, game.createdAt().toString());
        insertStatement.setString(6, writeMoves(game));
        insertStatement.setInt(7, game.timeControlMinutes());
        insertStatement.setInt(8, game.botGame() ? 1 : 0);
        insertStatement.setLong(9, game.storedWhiteMillis());
        insertStatement.setLong(10, game.storedBlackMillis());
        insertStatement.setString(11, writeClockStart(game));
    }

    void bindUpdatedRoom(PreparedStatement updateStatement, ChessGame game, int expectedRevision)
            throws SQLException {
        updateStatement.setString(1, game.black());
        updateStatement.setString(2, writeMoves(game));
        updateStatement.setLong(3, game.storedWhiteMillis());
        updateStatement.setLong(4, game.storedBlackMillis());
        updateStatement.setString(5, writeClockStart(game));
        updateStatement.setString(6, normalizeRoomCode(game.code()));
        updateStatement.setInt(7, expectedRevision);
    }

    StoredRoom readStoredRoom(ResultSet roomRow) throws SQLException {
        try {
            ChessGame game = readGame(roomRow);
            replaySavedMoves(game, roomRow.getString("moves"));
            return new StoredRoom(game, roomRow.getInt("revision"));
        } catch (RuntimeException exception) {
            throw new SQLException("La sala guardada contiene datos inválidos.", exception);
        }
    }

    static String normalizeRoomCode(String roomCode) {
        return roomCode.toUpperCase(Locale.ROOT);
    }

    private ChessGame readGame(ResultSet roomRow) throws SQLException {
        return new ChessGame(
                roomRow.getString("game_id"),
                roomRow.getString("room_code"),
                roomRow.getString("white_player"),
                roomRow.getString("black_player"),
                Instant.parse(roomRow.getString("created_at")),
                roomRow.getInt("time_control_minutes"),
                roomRow.getInt("bot_game") != 0,
                roomRow.getLong("white_millis"),
                roomRow.getLong("black_millis"),
                readClockStart(roomRow));
    }

    private Instant readClockStart(ResultSet roomRow) throws SQLException {
        String clockStartedAt = roomRow.getString("clock_started_at");
        return clockStartedAt == null ? null : Instant.parse(clockStartedAt);
    }

    private void replaySavedMoves(ChessGame game, String savedMoves) {
        if (savedMoves == null || savedMoves.isBlank()) {
            return;
        }
        for (String savedMove : savedMoves.split(MOVE_SEPARATOR)) {
            game.replay(savedMove);
        }
    }

    private String writeMoves(ChessGame game) {
        return String.join(MOVE_SEPARATOR, game.moves());
    }

    private String writeClockStart(ChessGame game) {
        return game.clockStartedAt() == null ? null : game.clockStartedAt().toString();
    }
}
