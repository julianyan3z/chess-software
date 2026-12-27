# Arquitectura

```mermaid
flowchart LR
    Browser[Navegador] --> Gateway[Kong API Gateway]
    Gateway --> Nginx[NGINX balanceador]
    Nginx --> ServerA[Servidor Javalin 1]
    Nginx --> ServerB[Servidor Javalin 2]
    ServerA --> DB[(Volumen SQLite)]
    ServerB --> DB
    ServerA --> Game[Dominio de ajedrez]
    ServerB --> Game
```

El módulo `backend/game` contiene las reglas y el estado del juego. `backend/match-service` conecta sus casos de uso con adaptadores HTTP y SQLite. `frontend` contiene los recursos estáticos que Maven copia al JAR bajo `/public`, desde donde Javalin los sirve. `backend/load-balancer` agrupa Compose, Kong y NGINX.
