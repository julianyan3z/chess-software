#!/usr/bin/env sh
set -eu
if command -v xdg-open >/dev/null 2>&1; then xdg-open http://localhost:8080
elif command -v open >/dev/null 2>&1; then open http://localhost:8080
else echo "Abre http://localhost:8080 en tu navegador."; fi
