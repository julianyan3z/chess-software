package software.ulpgc.chess.infrastructure.adapters.in.http.controllers;

import io.javalin.Javalin;

/** Registers a related group of HTTP routes. */
public interface HttpController {
    void registerRoutes(Javalin server);
}
