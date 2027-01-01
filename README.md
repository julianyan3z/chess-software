# Chess Rooms

Sistema de salas para jugar al ajedrez. Proyecto individual de Ingeniería de Software 2 (ULPGC).

![Tablero con una pieza seleccionada y sus destinos legales](docs/capturas/tablero.png)

## Índice

1. [Objetivo](#objetivo)
2. [Requisitos y dependencias](#requisitos-y-dependencias)
3. [Cómo ejecutarlo](#cómo-ejecutarlo)
4. [Cómo se conectan dos jugadores](#cómo-se-conectan-dos-jugadores)
5. [Arquitectura de sistemas](#arquitectura-de-sistemas)
6. [Arquitectura hexagonal del backend](#arquitectura-hexagonal-del-backend)
7. [Arquitectura hexagonal del frontend](#arquitectura-hexagonal-del-frontend)
8. [Estructura del repositorio](#estructura-del-repositorio)
9. [Modelo de datos](#modelo-de-datos)
10. [Contrato de comunicación](#contrato-de-comunicación)
11. [Aportación propia](#aportación-propia)
12. [Capturas](#capturas)
13. [Verificación](#verificación)
14. [Límites conocidos](#límites-conocidos)

## Objetivo

Permitir que dos personas jueguen una partida de ajedrez desde el navegador. Una crea una sala, la otra se une con un código y ambas ven el mismo tablero. El backend valida cada jugada y guarda la partida, de forma que se puede consultar o continuar después.

El sistema tiene dos aplicaciones separadas, frontend y backend, que se comunican mediante una API HTTP documentada. Las dos siguen la arquitectura hexagonal.

Qué se puede hacer:

- Crear una cuenta e iniciar sesión.
- Crear una sala de 3, 5, 10 o 30 minutos por jugador, o unirse a una existente.
- Jugar contra otra persona o contra un bot.
- Ver los destinos legales de cada pieza, los relojes y el histórico de movimientos.
- Volver a una partida empezada o mirar la de otros jugadores.
- Consultar las partidas ganadas, perdidas y en tablas.

## Requisitos y dependencias

| Para | Hace falta |
| --- | --- |
| Ejecutar con Docker | Docker Desktop con Docker Compose |
| Ejecutar sin Docker | JDK 17 o superior y Maven 3.9 |
| Pasar las pruebas del frontend | Node.js 20 o superior |

El código se compila para Java 17. Dependencias principales del backend: Javalin 6.1.3, SQLite JDBC 3.49.1.0 y SLF4J 2.0.12; las pruebas usan JUnit 5. Las versiones exactas están en los `pom.xml`. El frontend usa JavaScript sin paquetes externos.

## Cómo ejecutarlo

### Con Docker (recomendado)

Desde la raíz del proyecto:

```powershell
docker compose -f backend/load-balancer/docker-compose.yml up --build --scale chess-backend=2 -d
```

Abre <http://localhost:8080> o ejecuta `.\scripts\open-web.ps1` en Windows. Este comando compila el proyecto y arranca el frontend, dos réplicas del backend, el balanceador y el API Gateway.

Para detenerlo:

```powershell
docker compose -f backend/load-balancer/docker-compose.yml down
```

`down` conserva las partidas; `down -v` también borra la base de datos.

### Sin Docker

El backend es un proceso Java independiente. Compila los módulos desde la raíz:

```powershell
mvn package -DskipTests
```

En Windows, arranca el servidor con:

```powershell
java -cp "backend\match-service\target\chess-match-service-1.0-SNAPSHOT.jar;backend\match-service\target\dependency\*" software.ulpgc.chess.MatchServiceMain
```

En Linux o macOS:

```bash
java -cp "backend/match-service/target/chess-match-service-1.0-SNAPSHOT.jar:backend/match-service/target/dependency/*" software.ulpgc.chess.MatchServiceMain
```

Maven copia los archivos de `frontend/` al JAR y Javalin los sirve, así que el frontend queda disponible en la misma dirección, <http://localhost:8080>, y no necesita otro proceso.

### Configuración

El backend lee estas variables de entorno. Todas son opcionales:

| Variable | Valor por defecto | Uso |
| --- | --- | --- |
| `CHESS_PORT` | `8080` | Puerto HTTP del backend. |
| `CHESS_DB_PATH` | `data/match.db` | Base de datos de salas y partidas. |
| `CHESS_AUTH_DB_PATH` | `data/auth.db` | Base de datos de cuentas y sesiones. |
| `CHESS_PLAYER_DB_PATH` | `data/player.db` | Base de datos de perfiles. |

Con Docker, solo se publica el puerto `8080` y las tres bases de datos se guardan en el volumen `chess-core2_chess-sqlite`.

## Cómo se conectan dos jugadores

1. El primer jugador pulsa **Crear sala para dos**. El backend genera un código único de seis caracteres y la sala queda en estado `WAITING`.
2. Comparte el código con su rival.
3. El rival escribe el código y pulsa **Unirme**, o elige la sala en la lista **Salas disponibles**.
4. La sala pasa a `ACTIVE` y empieza a contar el reloj. Quien creó la sala juega con blancas y quien se une, con negras.

Cada navegador consulta la sala cada 2,5 segundos, y así recibe las jugadas del rival. Una sala con dos jugadores ya no admite más, pero cualquier usuario con cuenta puede mirar la partida.

## Arquitectura de sistemas

```mermaid
flowchart LR
    Frontend["Frontend<br/>(navegador)"] -- "HTTP + JSON<br/>puerto 8080" --> Kong["Kong<br/>API Gateway"]
    Kong --> Nginx["NGINX<br/>balanceador"]
    Nginx --> BackendOne["Backend Javalin 1"]
    Nginx --> BackendTwo["Backend Javalin 2"]
    BackendOne -- JDBC --> Database[("SQLite<br/>auth.db, player.db, match.db")]
    BackendTwo -- JDBC --> Database
```

| Parte | Responsabilidad |
| --- | --- |
| Frontend | Muestra las salas y el tablero, marca los destinos posibles y envía las jugadas. Nunca accede a la base de datos. |
| Kong | Único punto de entrada. Limita la API a 120 peticiones por minuto. |
| NGINX | Reparte las peticiones entre las réplicas del backend. |
| Backend | Identifica al jugador, coordina las salas, valida las jugadas y guarda las partidas. |
| SQLite | Conserva cuentas, sesiones, perfiles y partidas en un volumen compartido. |

El backend no guarda partidas en memoria entre peticiones. Por eso cualquier réplica puede responder a cualquier jugador.

## Arquitectura hexagonal del backend

Las dependencias apuntan siempre hacia el dominio. Ni el dominio ni los casos de uso conocen Javalin, JSON o SQLite.

```mermaid
flowchart LR
    Http["Adaptadores de entrada<br/>RoomController, AccountController"] --> PortsIn["Puertos de entrada<br/>CreateRoomUseCase, PlayMoveUseCase"]
    UseCases["Casos de uso<br/>CreateRoomService, PlayMoveService"] -. implementan .-> PortsIn
    UseCases --> Domain["Dominio<br/>ChessGame, ChessRules"]
    UseCases --> PortsOut["Puertos de salida<br/>RoomRepository, PasswordHasher"]
    Adapters["Adaptadores de salida<br/>SqliteRoomRepository, Pbkdf2PasswordHasher"] -. implementan .-> PortsOut
```

| Capa | Dónde está | Clases principales |
| --- | --- | --- |
| Dominio | módulo `backend/game` | `ChessGame` (estado de la partida), `ChessRules` (jugadas legales), `ChessGameClock` (reloj), `ChessBotMoveSelector` (bot), `PawnPromotionRule`, y en `movement` una regla por pieza y `CheckDetector` |
| Casos de uso | `architecture/usecases` | `CreateRoomService`, `JoinRoomService`, `PlayMoveService`, `ListRoomsService`, `FindRoomByCodeService`, `FindMatchByIdService`, `FindPlayerStatisticsService`, `RegisterPlayerService`, `LoginPlayerService`, `AuthenticatePlayerService` |
| Puertos de entrada | `architecture/ports/in` | Un contrato por acción, como `CreateRoomUseCase`; `RoomUseCases` y `AccountUseCases` los agrupan |
| Puertos de salida | `architecture/ports/out` | `RoomRepository`, `UserAccountRepository`, `PlayerSessionRepository`, `PlayerProfileRepository`, `PasswordHasher`, `SessionTokenGenerator`, `BotThinkingDelay` |
| Adaptador HTTP | `infrastructure/adapters/in/http` | `ChessHttpServer`, un controlador por grupo de rutas, `RequestPlayerAuthenticator`, `HttpErrorHandler` y las clases que leen y escriben JSON |
| Adaptadores de salida | `infrastructure/adapters/out` | Un repositorio SQLite por tabla, `Pbkdf2PasswordHasher`, `SecureRandomSessionTokenGenerator` y `FixedBotThinkingDelay` |
| Configuración | `infrastructure/configuration` | `ServerConfiguration` y las fábricas que conectan los casos de uso con sus adaptadores |

Salvo el dominio, las carpetas de la tabla están en `backend/match-service/src/main/java/software/ulpgc/chess`.

Ejemplo con una jugada: `RoomController` lee la petición y llama a `PlayMoveUseCase`. `PlayMoveService` recupera la sala con `RoomRepository`, pide a `ChessGame` que haga la jugada y vuelve a guardarla. `SqliteRoomRepository` es quien ejecuta el SQL.

## Arquitectura hexagonal del frontend

El frontend aplica la misma idea de forma más ligera:

```mermaid
flowchart LR
    Ui["Interfaz<br/>GameScreen, BoardView"] --> Application["Casos de uso<br/>ChessService, PlayerSession"]
    Ui --> Domain["Dominio<br/>PieceSelection, ChessClock"]
    Application --> Ports["Puertos<br/>ChessServicePort, SessionTokenStoragePort"]
    Adapters["Adaptadores<br/>HttpChessService, BrowserSessionTokenStorage"] -. implementan .-> Ports
    Adapters -- "HTTP + JSON" --> Backend["API del backend"]
```

| Capa | Carpeta | Contenido |
| --- | --- | --- |
| Interfaz | `frontend/ui` | Una clase por pantalla (`AuthenticationScreen`, `LobbyScreen` y `GameScreen`) y las vistas del tablero, los relojes, los movimientos y las salas |
| Casos de uso | `frontend/application` | `ChessService` (acciones del jugador) y `PlayerSession` (jugador conectado) |
| Dominio | `frontend/domain` | Movimientos de las piezas, selección, promoción, orientación del tablero y cuenta atrás |
| Puertos | `frontend/ports` | `ChessServicePort` y `SessionTokenStoragePort` |
| Adaptadores | `frontend/adapters` | `HttpChessService` y `http-api.js` (peticiones HTTP) y `BrowserSessionTokenStorage` (token de sesión) |

`app.js` solo crea estas piezas y las conecta. La interfaz nunca construye peticiones HTTP: se las pide a `ChessService`, y las pruebas sustituyen el adaptador por uno falso.

El frontend calcula los destinos legales solo como ayuda visual. **La decisión final siempre es del backend.**

Hay diagramas más detallados en [docs/architecture.md](docs/architecture.md).

## Estructura del repositorio

```text
backend/
  game/                         dominio: reglas y estado del ajedrez
  match-service/                casos de uso, puertos y adaptadores HTTP y SQLite
  load-balancer/
    docker-compose.yml          servicios y volumen de datos
    Dockerfile                  imagen del backend
    nginx/default.conf          reparto entre réplicas
    kong/kong.yml               rutas y límite de peticiones
frontend/
  domain/                       reglas, selección de piezas y reloj
  application/                  acciones del jugador y sesión
  ports/                        contratos con el servidor y el almacenamiento
  adapters/                     HTTP y almacenamiento del navegador
  ui/                           pantallas y vistas
  test/                         pruebas
  app.js                        conexión de las dependencias
docs/
  api-contract.md               contrato HTTP completo
  architecture.md               diagramas detallados
  capturas/                     capturas de la aplicación
scripts/open-web.ps1            abre la aplicación en el navegador
```

## Modelo de datos

| Concepto | Qué guarda | Tabla |
| --- | --- | --- |
| Usuario | Identificador, nombre de usuario, y sal y hash de la contraseña | `users` en `auth.db` |
| Sesión | Hash del token, usuario y fecha de caducidad (7 días) | `sessions` en `auth.db` |
| Perfil | Nombre visible del jugador | `player_profiles` en `player.db` |
| Sala y partida | Código, identificador, jugadores, fecha de creación, tiempo de cada uno y si juega el bot | `chess_rooms` en `match.db` |
| Movimientos | Jugadas en orden, como `e2e4`, o `e7e8q` si hay promoción | columna `moves` de `chess_rooms` |

Una sala contiene una sola partida. El tablero, el estado (`WAITING`, `ACTIVE` o `FINISHED`) y el resultado no se guardan: se obtienen repitiendo los movimientos y mirando el reloj. Así los datos guardados no pueden contradecirse. Las estadísticas de cada jugador se calculan de la misma forma.

## Contrato de comunicación

El frontend y el backend se comunican con HTTP y JSON. Todas las rutas, salvo `health`, `register` y `login`, exigen la cabecera `Authorization: Bearer <token>`.

| Ruta | Uso |
| --- | --- |
| `GET /api/health` | Comprobar que el backend responde. |
| `POST /api/register` | Crear una cuenta. |
| `POST /api/login` | Iniciar sesión. |
| `GET /api/me` | Consultar el jugador conectado. |
| `GET /api/me/statistics` | Consultar sus resultados. |
| `GET /api/rooms` | Listar las salas. |
| `POST /api/rooms` | Crear una sala, con tiempo y bot opcionales. |
| `GET /api/rooms/{code}` | Consultar el tablero, los relojes y el histórico. |
| `POST /api/rooms/{code}/join` | Unirse a una sala. |
| `POST /api/rooms/{code}/moves` | Enviar una jugada. |
| `GET /api/matches` | Listar las partidas; devuelve lo mismo que `GET /api/rooms`. |
| `GET /api/matches/{id}` | Consultar una partida por su identificador. |

Ejemplo de jugada:

```json
{ "from": "e2", "to": "e4" }
```

Los cuerpos y las respuestas completas están en [docs/api-contract.md](docs/api-contract.md).

### Errores

Los errores devuelven un mensaje con el formato `{ "error": "..." }`, que la interfaz muestra al jugador:

| Estado | Cuándo ocurre |
| --- | --- |
| `400` | Datos incompletos, jugada ilegal o jugada fuera de turno. |
| `401` | Falta la sesión o ha caducado. La interfaz vuelve al inicio de sesión. |
| `404` | La sala o la partida no existe. |
| `409` | Sala llena, sala sin rival, partida terminada o dos cambios a la vez sobre la misma sala. |
| `500` | Error interno. No se muestran detalles técnicos. |

Si un jugador cierra el navegador, su partida sigue guardada y puede volver a ella desde la lista de salas. Su reloj sigue corriendo cuando es su turno, y pierde si se le agota el tiempo.

## Aportación propia

**Jugar contra un bot.** Permite practicar sin esperar a un rival. Elige al azar entre las jugadas legales y evita capturar si tiene otra opción, para que la partida sea tranquila. Usa las mismas reglas, salas y persistencia que una partida entre dos personas, así que encaja en el sistema sin duplicar nada: la lógica está en `ChessBotMoveSelector` y `BotTurnPlayer`.

**Ayudas para jugar.** Estas mejoras hacen más clara la partida:

- Al elegir una pieza se marcan sus destinos legales y las capturas.
- Cada jugador ve sus piezas abajo: el tablero se gira para las negras.
- Al promocionar un peón se elige entre dama, torre, alfil y caballo.
- Cada jugador ve cuántas partidas ha ganado, perdido y empatado.

**Varias réplicas del backend.** Kong y NGINX permiten repartir el trabajo entre varios servidores. Para que dos réplicas no pisen los cambios de la otra, cada sala lleva un número de revisión: si alguien la modificó antes, el segundo cambio se rechaza con `409`.

## Capturas

**Creación de una sala.** El código se comparte con el rival:

![Sala esperando rival con su código](docs/capturas/sala.png)

**Unión a una sala.** El segundo jugador escribe el código o la elige en la lista:

![Segundo jugador uniéndose a la sala](docs/capturas/union.png)

**Tablero en juego.** Es la primera imagen de este documento. Esta es la misma posición vista por quien juega con negras:

![Tablero desde el lado de las negras](docs/capturas/tablero-negras.png)

**Partida registrada.** Termina en jaque mate y conserva su histórico:

![Partida terminada con su histórico](docs/capturas/partida.png)

**Promoción de un peón:**

![Elección de la pieza de promoción](docs/capturas/promocion.png)

**Resultados del jugador** en la pantalla de salas:

![Pantalla de salas con los resultados](docs/capturas/resultados.png)

## Verificación

### Pruebas automáticas

Backend, desde la raíz:

```powershell
mvn test
```

Frontend, desde la carpeta `frontend/`:

```powershell
npm test
```

| Parte | Pruebas | Qué comprueban |
| --- | --- | --- |
| Dominio del backend | 48 | Movimientos, jaque, mate, tablas, promoción, tiempo y bot |
| Servicio del backend | 27 | Casos de uso, estadísticas, JSON, contraseñas, SQLite y configuración |
| Frontend | 30 | Reglas, selección, reloj, orientación, sesión, textos y errores HTTP |

Todas pasan en la última ejecución.

**Dobles de prueba.** Los casos de uso del backend se prueban con repositorios en memoria, como `InMemoryRoomRepository`, en lugar de SQLite. En el frontend, `ChessService` se prueba con un adaptador falso en lugar de HTTP. En ningún caso hay que modificar el caso de uso.

### Comprobación manual

Hecha con un clon limpio del repositorio, arrancado con Docker y dos réplicas del backend:

| Comprobación | Resultado |
| --- | --- |
| Dos navegadores juegan en la misma sala hasta el jaque mate | Ambos ven las mismas jugadas y gana quien corresponde |
| Jugada ilegal (`e2` a `e5`) | `400`: «Ese movimiento es ilegal o deja a tu rey en jaque.» |
| Jugada fuera de turno | `400`: «No es el turno de ...» |
| Jugada sin casilla de destino | `400`: «Casilla inválida: use a1-h8.» |
| Jugar sin rival | `409`: «La sala necesita dos jugadores.» |
| Unirse a una sala llena | `409`: «La sala ya tiene dos jugadores.» |
| Consultar una sala que no existe | `404`: «No existe la sala ZZZZZZ.» |
| Petición sin sesión | `401`: «Inicia sesión para continuar.» |
| Varias peticiones seguidas a `GET /api/health` | Responden las dos réplicas |
| Reiniciar el backend y consultar la sala | Conserva el estado y las jugadas `e2e4` y `e7e5` |

Para repetirla, abre la aplicación en una ventana normal y en otra de incógnito, con una cuenta en cada una.

## Límites conocidos

**Reglas.** Se valida el movimiento de todas las piezas, el jaque, el jaque mate, el ahogado, la promoción y el tiempo. No se incluyen:

- El enroque ni la captura al paso.
- Las tablas por material insuficiente, triple repetición, 50 jugadas o acuerdo entre jugadores. Estas partidas siguen hasta que termina el tiempo de un jugador.

**Comunicación.** El frontend pregunta al servidor cada 2,5 segundos en lugar de usar WebSocket, así que una jugada del rival puede tardar ese tiempo en aparecer. El límite de 120 peticiones por minuto se cuenta por dirección IP.

**Persistencia y concurrencia.** SQLite permite un solo escritor a la vez. Es suficiente para este proyecto, con las réplicas en una misma máquina, pero para repartirlas en varias haría falta otra base de datos.

**Partidas guardadas.** Si una partida antigua contiene una jugada que las reglas actuales no aceptan, se omite de la lista y se avisa en el registro del servidor.

**Bot.** Tiene una sola estrategia, no tiene niveles de dificultad y siempre promociona a dama.
