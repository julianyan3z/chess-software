package software.ulpgc.chess.infrastructure.adapters.in.http;

import io.javalin.Javalin;
import io.javalin.http.Context;
import software.ulpgc.chess.architecture.domain.ChessGame;
import software.ulpgc.chess.architecture.model.AuthenticatedPlayer;
import software.ulpgc.chess.architecture.model.LoginSession;
import software.ulpgc.chess.architecture.ports.in.AccountUseCases;
import software.ulpgc.chess.architecture.ports.in.RoomUseCases;
import software.ulpgc.chess.infrastructure.adapters.in.http.json.ChessGameJsonSerializer;
import software.ulpgc.chess.infrastructure.adapters.in.http.json.ErrorJsonSerializer;
import software.ulpgc.chess.infrastructure.adapters.in.http.json.JsonRequestReader;
import software.ulpgc.chess.infrastructure.adapters.in.http.json.PlayerJsonSerializer;

import java.io.IOException;
import java.util.NoSuchElementException;

/** Javalin adapter for the JSON API and the browser interface. */
public final class ChessHttpServer {
    private static final String API_PREFIX="/api";
    private final int port;
    private final RoomUseCases roomUseCases;
    private final AccountUseCases accountUseCases;
    private final PlayerJsonSerializer playerJsonSerializer = new PlayerJsonSerializer();
    private final ChessGameJsonSerializer chessGameJsonSerializer = new ChessGameJsonSerializer();
    private Javalin app;

    public ChessHttpServer(int port,RoomUseCases roomUseCases,AccountUseCases accountUseCases) {
        this.port=port; this.roomUseCases=roomUseCases; this.accountUseCases=accountUseCases;
    }

    public void start() {
        app=Javalin.create(config -> config.staticFiles.add("/public"));
        app.get("/",ctx -> ctx.redirect("/index.html"));
        app.get(API_PREFIX+"/health",ctx -> {
            ctx.header("X-Backend-Instance",System.getenv().getOrDefault("HOSTNAME","local"));
            ctx.contentType("application/json"); ctx.result("{\"status\":\"ok\"}");
        });
        app.post(API_PREFIX+"/register",ctx -> accountRequest(ctx,true));
        app.post(API_PREFIX+"/login",ctx -> accountRequest(ctx,false));
        app.get(API_PREFIX+"/me",ctx -> {
            AuthenticatedPlayer player=authenticatedPlayer(ctx);
            respond(ctx,200,playerJsonSerializer.serializePlayer(player));
        });
        app.get(API_PREFIX+"/rooms",ctx -> { authenticatedPlayer(ctx); respond(ctx,200,chessGameJsonSerializer.serializeGames(roomUseCases.listRooms().listRooms())); });
        app.post(API_PREFIX+"/rooms",ctx -> createRoom(ctx));
        app.get(API_PREFIX+"/rooms/{code}",ctx -> { authenticatedPlayer(ctx); respond(ctx,200,chessGameJsonSerializer.serializeGame(roomUseCases.findRoomByCode().findRoomByCode(ctx.pathParam("code")))); });
        app.post(API_PREFIX+"/rooms/{code}/join",ctx -> joinRoom(ctx));
        app.post(API_PREFIX+"/rooms/{code}/moves",ctx -> playMove(ctx));
        app.get(API_PREFIX+"/matches",ctx -> { authenticatedPlayer(ctx); respond(ctx,200,chessGameJsonSerializer.serializeGames(roomUseCases.listRooms().listRooms())); });
        app.get(API_PREFIX+"/matches/{id}",ctx -> {
            authenticatedPlayer(ctx);
            ChessGame game=roomUseCases.findMatchById().findMatchById(ctx.pathParam("id"));
            respond(ctx,200,chessGameJsonSerializer.serializeGame(game));
        });
        app.exception(Exception.class,(exception,ctx) -> handleError(ctx,exception));
        app.start(port);
    }

    public void stop() { if(app!=null) app.stop(); }

    private void accountRequest(Context ctx,boolean register) throws IOException {
        JsonRequestReader requestReader = new JsonRequestReader(ctx.body());
        String username = requestReader.readText("username");
        String password = requestReader.readText("password");
        LoginSession session=register?accountUseCases.registerPlayer().registerPlayer(username,password)
                :accountUseCases.loginPlayer().loginPlayer(username,password);
        respond(ctx,register?201:200,playerJsonSerializer.serializeLoginSession(session));
    }

    private void createRoom(Context ctx) throws IOException {
        AuthenticatedPlayer player=authenticatedPlayer(ctx);
        JsonRequestReader requestReader = new JsonRequestReader(ctx.body());
        ChessGame game=roomUseCases.createRoom().createRoom(player.nickname(),requestReader.readInteger("timeControl",10),requestReader.readBoolean("bot"));
        respond(ctx,201,chessGameJsonSerializer.serializeGame(game));
    }

    private void joinRoom(Context ctx) throws IOException {
        AuthenticatedPlayer player=authenticatedPlayer(ctx);
        ChessGame game=roomUseCases.joinRoom().joinRoom(ctx.pathParam("code"),player.nickname());
        respond(ctx,200,chessGameJsonSerializer.serializeGame(game));
    }

    private void playMove(Context ctx) throws IOException {
        AuthenticatedPlayer player=authenticatedPlayer(ctx);
        JsonRequestReader requestReader = new JsonRequestReader(ctx.body());
        ChessGame game=roomUseCases.playMove().playMove(ctx.pathParam("code"),player.nickname(),requestReader.readText("from"),requestReader.readText("to"));
        respond(ctx,200,chessGameJsonSerializer.serializeGame(game));
    }

    private AuthenticatedPlayer authenticatedPlayer(Context ctx) throws IOException {
        String header=ctx.header("Authorization");
        String token=header!=null && header.startsWith("Bearer ")?header.substring(7):null;
        return accountUseCases.authenticatePlayer().authenticatePlayer(token);
    }

    private static void handleError(Context ctx,Exception exception) {
        int status=exception instanceof NoSuchElementException?404
                :exception instanceof IllegalArgumentException?400
                :exception instanceof IllegalStateException?409:500;
        if(status==500) exception.printStackTrace();
        ctx.status(status).contentType("application/json");
        String message=status==500?"Error interno del servidor.":exception.getMessage();
        ctx.result(new ErrorJsonSerializer().serialize(message));
    }

    private static void respond(Context ctx,int status,String json) {
        ctx.status(status).contentType("application/json; charset=utf-8").result(json);
    }
}
