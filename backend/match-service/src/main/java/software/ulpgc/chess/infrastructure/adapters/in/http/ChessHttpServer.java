package software.ulpgc.chess.infrastructure.adapters.in.http;

import io.javalin.Javalin;
import io.javalin.http.Context;
import software.ulpgc.chess.architecture.domain.ChessGame;
import software.ulpgc.chess.architecture.model.AuthenticatedPlayer;
import software.ulpgc.chess.architecture.model.LoginSession;
import software.ulpgc.chess.architecture.ports.in.AccountUseCases;
import software.ulpgc.chess.architecture.ports.in.RoomUseCases;

import java.io.IOException;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.StringJoiner;

/** Javalin adapter for the JSON API and the browser interface. */
public final class ChessHttpServer {
    private static final String API_PREFIX="/api";
    private final int port;
    private final RoomUseCases roomService;
    private final AccountUseCases accountUseCases;
    private Javalin app;

    public ChessHttpServer(int port,RoomUseCases roomService,AccountUseCases accountUseCases) {
        this.port=port; this.roomService=roomService; this.accountUseCases=accountUseCases;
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
            respond(ctx,200,"{\"userId\":"+Json.quote(player.userId())+",\"username\":"+Json.quote(player.username())+",\"nickname\":"+Json.quote(player.nickname())+"}");
        });
        app.get(API_PREFIX+"/rooms",ctx -> { authenticatedPlayer(ctx); respond(ctx,200,jsonRooms(roomService.listRooms())); });
        app.post(API_PREFIX+"/rooms",ctx -> createRoom(ctx));
        app.get(API_PREFIX+"/rooms/{code}",ctx -> { authenticatedPlayer(ctx); respond(ctx,200,jsonRoom(roomService.getRoom(ctx.pathParam("code")))); });
        app.post(API_PREFIX+"/rooms/{code}/join",ctx -> joinRoom(ctx));
        app.post(API_PREFIX+"/rooms/{code}/moves",ctx -> playMove(ctx));
        app.get(API_PREFIX+"/matches",ctx -> { authenticatedPlayer(ctx); respond(ctx,200,jsonRooms(roomService.listRooms())); });
        app.get(API_PREFIX+"/matches/{id}",ctx -> {
            authenticatedPlayer(ctx);
            ChessGame game=roomService.listRooms().stream().filter(candidate->candidate.id().equals(ctx.pathParam("id")))
                    .findFirst().orElseThrow(()->new NoSuchElementException("No existe la partida."));
            respond(ctx,200,jsonRoom(game));
        });
        app.exception(Exception.class,(exception,ctx) -> handleError(ctx,exception));
        app.start(port);
    }

    public void stop() { if(app!=null) app.stop(); }

    private void accountRequest(Context ctx,boolean register) throws IOException {
        String username=Json.field(ctx.body(),"username");
        String password=Json.field(ctx.body(),"password");
        LoginSession session=register?accountUseCases.registerPlayer().registerPlayer(username,password)
                :accountUseCases.loginPlayer().loginPlayer(username,password);
        String player="{\"userId\":"+Json.quote(session.player().userId())
                +",\"username\":"+Json.quote(session.player().username())
                +",\"nickname\":"+Json.quote(session.player().nickname())+"}";
        respond(ctx,register?201:200,"{\"token\":"+Json.quote(session.sessionToken())+",\"player\":"+player+"}");
    }

    private void createRoom(Context ctx) throws IOException {
        AuthenticatedPlayer player=authenticatedPlayer(ctx);
        String body=ctx.body();
        ChessGame game=roomService.createRoom(player.nickname(),Json.integerField(body,"timeControl",10),Json.booleanField(body,"bot"));
        respond(ctx,201,jsonRoom(game));
    }

    private void joinRoom(Context ctx) throws IOException {
        AuthenticatedPlayer player=authenticatedPlayer(ctx);
        ChessGame game=roomService.joinRoom(ctx.pathParam("code"),player.nickname());
        respond(ctx,200,jsonRoom(game));
    }

    private void playMove(Context ctx) throws IOException {
        AuthenticatedPlayer player=authenticatedPlayer(ctx);
        String body=ctx.body();
        ChessGame game=roomService.playMove(ctx.pathParam("code"),player.nickname(),Json.field(body,"from"),Json.field(body,"to"));
        respond(ctx,200,jsonRoom(game));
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
        ctx.result("{\"error\":"+Json.quote(message)+"}");
    }

    private static void respond(Context ctx,int status,String json) {
        ctx.status(status).contentType("application/json; charset=utf-8").result(json);
    }

    private static String jsonRooms(List<ChessGame> games) {
        StringJoiner result=new StringJoiner(",","[","]");
        for(ChessGame game:games) result.add(jsonRoom(game));
        return result.toString();
    }

    private static String jsonRoom(ChessGame game) {
        StringJoiner board=new StringJoiner(",","[","]");
        for(String piece:game.board()) board.add(Json.quote(piece));
        StringJoiner moves=new StringJoiner(",","[","]");
        for(String move:game.moves()) moves.add(Json.quote(move));
        String checkedPlayer=game.checkedPlayer();
        return "{"
                +"\"id\":"+Json.quote(game.id())
                +",\"code\":"+Json.quote(game.code())
                +",\"white\":"+Json.quote(game.white())
                +",\"black\":"+Json.quote(game.black())
                +",\"createdAt\":"+Json.quote(game.createdAt().toString())
                +",\"timeControlMinutes\":"+game.timeControlMinutes()
                +",\"botGame\":"+game.botGame()
                +",\"whiteTimeMillis\":"+game.whiteTimeLeftMillis()
                +",\"blackTimeMillis\":"+game.blackTimeLeftMillis()
                +",\"status\":"+Json.quote(game.status())
                +",\"finishReason\":"+Json.quote(game.finishReason())
                +",\"winner\":"+Json.quote(game.winner())
                +",\"finishMessage\":"+Json.quote(game.finishMessage())
                +",\"turn\":"+Json.quote(game.currentTurn())
                +",\"currentPlayer\":"+Json.quote(game.currentPlayer())
                +",\"check\":"+(checkedPlayer!=null)
                +",\"checkedPlayer\":"+Json.quote(checkedPlayer)
                +",\"board\":"+board
                +",\"moves\":"+moves+"}";
    }
}
