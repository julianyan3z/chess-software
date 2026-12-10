$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $MyInvocation.MyCommand.Path
$serviceDir = Join-Path $root 'backend/match-service'
$gameJar = Join-Path $root 'backend/game/target/chess-game-1.0-SNAPSHOT.jar'
$serviceJar = Join-Path $serviceDir 'target/chess-match-service-1.0-SNAPSHOT.jar'
$dependencies = Join-Path $serviceDir 'target/dependency/*'

Push-Location $root
try {
    mvn -B -f (Join-Path $root 'pom.xml') -pl backend/match-service -am package -DskipTests
    if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
    java -cp "$gameJar;$serviceJar;$dependencies" software.ulpgc.chess.MatchServiceMain
}
finally {
    Pop-Location
}
