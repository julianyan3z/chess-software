package software.ulpgc.chess.infrastructure.adapters.in.http.json;

import software.ulpgc.chess.architecture.model.AuthenticatedPlayer;
import software.ulpgc.chess.architecture.model.LoginSession;

/** Converts players and their sessions to JSON. */
public final class PlayerJsonSerializer {
    public String serializePlayer(AuthenticatedPlayer player) {
        return new JsonObjectBuilder()
                .addText("userId", player.userId())
                .addText("username", player.username())
                .addText("nickname", player.nickname())
                .build();
    }

    public String serializeLoginSession(LoginSession loginSession) {
        return new JsonObjectBuilder()
                .addText("token", loginSession.sessionToken())
                .addRawJson("player", serializePlayer(loginSession.player()))
                .build();
    }
}
