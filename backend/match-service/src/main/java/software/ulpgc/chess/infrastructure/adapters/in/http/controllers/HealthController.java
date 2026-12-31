package software.ulpgc.chess.infrastructure.adapters.in.http.controllers;

import io.javalin.Javalin;
import io.javalin.http.Context;
import io.javalin.http.HttpStatus;
import software.ulpgc.chess.infrastructure.adapters.in.http.json.JsonResponseWriter;

/** Reports that this backend instance is available. */
public final class HealthController implements HttpController {
    private static final String BACKEND_INSTANCE_HEADER = "X-Backend-Instance";
    private static final String HEALTHY_STATUS_JSON = "{\"status\":\"ok\"}";
    private final String backendInstanceName;
    private final JsonResponseWriter jsonResponseWriter = new JsonResponseWriter();

    public HealthController(String backendInstanceName) {
        this.backendInstanceName = backendInstanceName;
    }

    @Override
    public void registerRoutes(Javalin server) {
        server.get("/api/health", this::showHealthStatus);
    }

    private void showHealthStatus(Context requestContext) {
        requestContext.header(BACKEND_INSTANCE_HEADER, backendInstanceName);
        jsonResponseWriter.writeResponse(requestContext, HttpStatus.OK, HEALTHY_STATUS_JSON);
    }
}
