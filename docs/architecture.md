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

## Arquitectura hexagonal del backend

```mermaid
flowchart LR
    Http[HTTP] --> HttpServer[ChessHttpServer]
    HttpServer --> HttpAdapter[Controllers: AccountController, RoomController, MatchController]
    HttpAdapter --> RoomInput[RoomUseCases input port]
    HttpAdapter --> AccountInput[AccountUseCases input port]
    RoomUseCase[Room use cases: CreateRoomService, JoinRoomService, PlayMoveService...] -.implements.-> RoomInput
    AccountUseCase[Account use cases: RegisterPlayerService, LoginPlayerService...] -.implements.-> AccountInput
    RoomUseCase --> Domain[ChessGame]
    RoomUseCase --> RoomPort[RoomRepository port]
    AccountUseCase --> AccountPort[UserAccountRepository port]
    AccountUseCase --> SessionPort[PlayerSessionRepository port]
    AccountUseCase --> ProfilePort[PlayerProfileRepository port]
    AccountUseCase --> SecurityPorts[PasswordHasher and SessionTokenGenerator ports]
    SecurityPorts -.implementado por.-> SecurityAdapters[Pbkdf2PasswordHasher and SecureRandomSessionTokenGenerator]
    RoomPort -.implementado por.-> RoomSqlite[SqliteRoomRepository]
    AccountPort -.implementado por.-> AccountSqlite[SqliteUserAccountRepository]
    SessionPort -.implementado por.-> SessionSqlite[SqlitePlayerSessionRepository]
    ProfilePort -.implementado por.-> ProfileSqlite[SqlitePlayerProfileRepository]
    RoomSqlite --> Database[(SQLite)]
    AccountSqlite --> Database
    SessionSqlite --> Database
    ProfileSqlite --> Database
```

`ChessHttpServer` arranca el servidor y los controladores traducen HTTP a llamadas de los puertos de entrada `RoomUseCases` y `AccountUseCases`. Cada acción tiene su propio contrato y su propia clase: por ejemplo, `CreateRoomService` implementa `CreateRoomUseCase`. Estas clases contienen la lógica de aplicación y usan interfaces de salida. Los adaptadores SQLite implementan las interfaces de persistencia; el dominio de ajedrez no depende de Javalin ni de JDBC.

## Arquitectura ligera del frontend

```mermaid
flowchart LR
    Browser[Eventos del navegador] --> UI[app.js]
    UI --> Application[ChessService]
    Application --> Port[ChessServicePort]
    Port -.implementado por.-> Adapter[HttpChessService]
    Adapter --> HttpApi[http-api.js]
    HttpApi --> Backend[API Javalin]
    Fake[Adaptador falso de pruebas] -.implementa.-> Port
```

La interfaz compone el servicio con el adaptador HTTP en `app.js`. Las pruebas inyectan un adaptador falso en `ChessService`; el caso de uso se ejecuta sin navegador ni backend.
