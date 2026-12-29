package software.ulpgc.chess.infrastructure.adapters.out;

import software.ulpgc.chess.architecture.domain.ChessGame;
import software.ulpgc.chess.architecture.model.StoredRoom;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.Instant;
import java.util.Locale;

/** Maps chess rooms between the domain model and SQLite rows. */
final class SqliteRoomMapper {
    void bindNewRoom(PreparedStatement statement, ChessGame game) throws SQLException {
        statement.setString(1, game.code().toUpperCase(Locale.ROOT));
        statement.setString(2, game.id());
        statement.setString(3, game.white());
        statement.setString(4, game.black());
        statement.setString(5, game.createdAt().toString());
        statement.setString(6, String.join(",", game.moves()));
        statement.setInt(7, game.timeControlMinutes());
        statement.setInt(8, game.botGame() ? 1 : 0);
        statement.setLong(9, game.storedWhiteMillis());
        statement.setLong(10, game.storedBlackMillis());
        statement.setString(11, clockStartedAt(game));
    }

    void bindUpdatedRoom(PreparedStatement statement, ChessGame game, int expectedRevision) throws SQLException {
        statement.setString(1, game.white());
        statement.setString(2, game.black());
        statement.setString(3, game.createdAt().toString());
        statement.setString(4, String.join(",", game.moves()));
        statement.setInt(5, game.timeControlMinutes());
        statement.setInt(6, game.botGame() ? 1 : 0);
        statement.setLong(7, game.storedWhiteMillis());
        statement.setLong(8, game.storedBlackMillis());
        statement.setString(9, clockStartedAt(game));
        statement.setString(10, game.code().toUpperCase(Locale.ROOT));
        statement.setInt(11, expectedRevision);
    }

    StoredRoom readStoredRoom(ResultSet resultSet) throws SQLException {
        try {
            ChessGame game = readGame(resultSet);
            replaySavedMoves(game, resultSet.getString("moves"));
            return new StoredRoom(game, resultSet.getInt("revision"));
        } catch (RuntimeException exception) {
            throw new SQLException("La sala guardada contiene datos inválidos.", exception);
        }
    }

    private ChessGame readGame(ResultSet resultSet) throws SQLException {
        return new ChessGame(
                resultSet.getString("game_id"),
                resultSet.getString("room_code"),
                resultSet.getString("white_player"),
                resultSet.getString("black_player"),
                Instant.parse(resultSet.getString("created_at")),
                resultSet.getInt("time_control_minutes"),
                resultSet.getInt("bot_game") != 0,
                resultSet.getLong("white_millis"),
                resultSet.getLong("black_millis"),
                readClockStart(resultSet));
    }

    private Instant readClockStart(ResultSet resultSet) throws SQLException {
        String clockStartedAt = resultSet.getString("clock_started_at");
        return clockStartedAt == null ? null : Instant.parse(clockStartedAt);
    }

    private static String clockStartedAt(ChessGame game) {
        return game.clockStartedAt() == null ? null : game.clockStartedAt().toString();
    }

    private void replaySavedMoves(ChessGame game, String savedMoves) {
        if (savedMoves == null || savedMoves.isBlank()) {
            return;
        }
        for (String move : savedMoves.split(",")) {
            game.replay(move);
        }
    }
}
