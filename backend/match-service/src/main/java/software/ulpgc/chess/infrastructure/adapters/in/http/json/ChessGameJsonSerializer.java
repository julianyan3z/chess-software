package software.ulpgc.chess.infrastructure.adapters.in.http.json;

import software.ulpgc.chess.architecture.domain.ChessGame;

import java.util.List;
import java.util.stream.Collectors;

/** Converts chess games to the room object defined in the API contract. */
public final class ChessGameJsonSerializer {
    public String serializeGames(List<ChessGame> games) {
        return games.stream().map(this::serializeGame).collect(Collectors.joining(",", "[", "]"));
    }

    public String serializeGame(ChessGame game) {
        JsonObjectBuilder gameJson = new JsonObjectBuilder();
        addDetails(gameJson, game);
        addClock(gameJson, game);
        addResult(gameJson, game);
        addTurn(gameJson, game);
        addPosition(gameJson, game);
        return gameJson.build();
    }

    private void addDetails(JsonObjectBuilder gameJson, ChessGame game) {
        gameJson.addText("id", game.id())
                .addText("code", game.code())
                .addText("white", game.white())
                .addText("black", game.black())
                .addText("createdAt", game.createdAt().toString())
                .addNumber("timeControlMinutes", game.timeControlMinutes())
                .addBoolean("botGame", game.botGame());
    }

    private void addClock(JsonObjectBuilder gameJson, ChessGame game) {
        gameJson.addNumber("whiteTimeMillis", game.whiteTimeLeftMillis())
                .addNumber("blackTimeMillis", game.blackTimeLeftMillis());
    }

    private void addResult(JsonObjectBuilder gameJson, ChessGame game) {
        gameJson.addText("status", game.status())
                .addText("finishReason", game.finishReason())
                .addText("winner", game.winner())
                .addText("finishMessage", game.finishMessage());
    }

    private void addTurn(JsonObjectBuilder gameJson, ChessGame game) {
        String checkedPlayerName = game.checkedPlayer();
        gameJson.addText("turn", game.currentTurn())
                .addText("currentPlayer", game.currentPlayer())
                .addBoolean("check", checkedPlayerName != null)
                .addText("checkedPlayer", checkedPlayerName);
    }

    private void addPosition(JsonObjectBuilder gameJson, ChessGame game) {
        gameJson.addTextList("board", List.of(game.board()))
                .addTextList("moves", game.moves());
    }
}
