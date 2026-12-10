#!/usr/bin/env sh
set -eu
ROOT=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)
MATCH="$ROOT/backend/match-service"

mvn -B -f "$ROOT/pom.xml" -pl backend/match-service -am package -DskipTests
GAME_JAR="$ROOT/backend/game/target/chess-game-1.0-SNAPSHOT.jar"
MATCH_JAR="$MATCH/target/chess-match-service-1.0-SNAPSHOT.jar"
DEPENDENCIES="$MATCH/target/dependency/*"

cd "$ROOT"
exec java -cp "$GAME_JAR:$MATCH_JAR:$DEPENDENCIES" software.ulpgc.chess.MatchServiceMain
