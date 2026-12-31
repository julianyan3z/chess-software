package software.ulpgc.chess.infrastructure.adapters.in.http;

import io.javalin.Javalin;
import software.ulpgc.chess.infrastructure.adapters.in.http.controllers.HttpController;

import java.util.List;

/** Runs the Javalin server that offers the JSON API and the browser interface. */
public final class ChessHttpServer {
    private static final String FRONTEND_RESOURCES_FOLDER = "/public";
    private final int port;
    private final Javalin javalinServer;

    public ChessHttpServer(int port, List<HttpController> controllers) {
        this.port = port;
        this.javalinServer = createServer(controllers);
    }

    public void start() {
        javalinServer.start(port);
    }

    public void stop() {
        javalinServer.stop();
    }

    private static Javalin createServer(List<HttpController> controllers) {
        Javalin server = Javalin.create(configuration -> configuration.staticFiles.add(FRONTEND_RESOURCES_FOLDER));
        server.get("/", requestContext -> requestContext.redirect("/index.html"));
        controllers.forEach(controller -> controller.registerRoutes(server));
        server.exception(Exception.class, new HttpErrorHandler());
        return server;
    }
}
