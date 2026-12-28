# Chess Rooms

Aplicación de ajedrez en Java 17. El servidor usa Javalin, sirve la interfaz web y expone la API. Docker Compose ejecuta Kong como API Gateway, NGINX como balanceador y varias instancias del servidor.

## Ejecutar

Requisitos: Docker Desktop con Docker Compose.

Desde la raíz del proyecto:

```powershell
docker compose -f backend/load-balancer/docker-compose.yml up --build --scale chess-backend=2 -d
```

Abre <http://localhost:8080> o ejecuta `.\scripts\open-web.ps1` en Windows. Para detenerlo:

```powershell
docker compose -f backend/load-balancer/docker-compose.yml down
```

La base de datos se guarda en el volumen Docker `chess-core2_chess-sqlite`. `down` conserva los datos; `down -v` los borra.

## Estructura

```text
backend/
  game/                         reglas y estado de ajedrez
  match-service/                servidor Javalin, casos de uso y SQLite
  load-balancer/
    docker-compose.yml          servicios y volumen persistente
    Dockerfile                  imagen del servidor Java
    nginx/default.conf          reparto de peticiones entre réplicas
    kong/kong.yml                rutas y límite de solicitudes del API Gateway
frontend/
  application/                  acciones que usa la interfaz
  ports/                        contrato entre aplicación y servidor
  adapters/                     transporte HTTP y adaptación a rutas
  app.js                        interfaz y composición de dependencias
  test/                         dobles de prueba para casos de uso
docs/architecture.md            esquema de componentes
scripts/open-web.ps1            abre la aplicación en el navegador
```

`SqliteDialect` centraliza las sentencias y la creación de tablas específicas de SQLite. Los repositorios JDBC las ejecutan; los casos de uso del backend dependen de puertos y no contienen SQL. En el frontend, `ChessService` contiene las acciones de la aplicación, `ChessServicePort` define sus operaciones y `HttpChessService` las conecta con el adaptador HTTP. `app.js` monta esas dependencias y actualiza la interfaz.

Las comprobaciones del servicio del frontend usan el test runner integrado de Node.js y un adaptador falso, sin instalar dependencias. Desde `frontend/`, ejecuta `npm test`.

## Arquitectura Docker

```text
Navegador → Kong (:8080) → NGINX → instancias Javalin → volumen SQLite
```

Kong enruta `/api` y la web; limita el API a 120 solicitudes por minuto. NGINX distribuye peticiones entre las instancias disponibles. Todas usan tres bases SQLite en el volumen compartido: `auth.db`, `player.db` y `match.db`.

## Funcionalidad y límites

- Registro e inicio de sesión; las contraseñas se derivan con PBKDF2 y las sesiones se guardan como hashes.
- Salas para dos cuentas, historial de movimientos y relojes de 3, 5, 10 o 30 minutos.
- Modo contra un bot que escoge una jugada legal aleatoria.
- Detección de jaque, jaque mate y tablas por ahogado. Se impiden las jugadas que dejan al propio rey en jaque.

Las reglas todavía no cubren todas las situaciones oficiales: faltan enroque, promoción de peones y captura al paso. El bot no tiene niveles de dificultad.

## API

La web y el backend usan el origen `http://localhost:8080`. Excepto `GET /api/health`, `POST /api/register` y `POST /api/login`, las rutas requieren `Authorization: Bearer <token>`.

El detalle de cuerpos JSON, respuestas, estados y errores está en [docs/api-contract.md](docs/api-contract.md).

| Ruta | Uso |
| --- | --- |
| `GET /api/health` | Estado y nombre de la réplica. |
| `POST /api/register` / `POST /api/login` | Crear cuenta o iniciar sesión. |
| `GET /api/me` | Consultar la sesión actual. |
| `GET /api/rooms` | Listar salas. |
| `POST /api/rooms` | Crear sala con control de tiempo y opción de bot. |
| `GET /api/rooms/{code}` | Consultar tablero, reloj e historial. |
| `POST /api/rooms/{code}/join` | Unirse a una sala. |
| `POST /api/rooms/{code}/moves` | Enviar una jugada. |
