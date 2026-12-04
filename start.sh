#!/usr/bin/env bash
set -e

ROOT_DIR="$(cd "$(dirname "$0")" && pwd)"

cleanup() {
  if [[ -n "${BACKEND_PID:-}" ]]; then
    kill "$BACKEND_PID" 2>/dev/null || true
  fi

  if [[ -n "${FRONTEND_PID:-}" ]]; then
    kill "$FRONTEND_PID" 2>/dev/null || true
  fi
}

trap cleanup EXIT INT TERM

echo "Iniciando backend en http://localhost:8080"
cd "$ROOT_DIR"
./mvnw spring-boot:run &
BACKEND_PID=$!

echo "Iniciando frontend en http://localhost:5173"
cd "$ROOT_DIR/../import-tdf-frontend"
npm run dev -- --host 127.0.0.1 &
FRONTEND_PID=$!

echo ""
echo "IMPORT TDF levantado."
echo "Frontend: http://localhost:5173"
echo "Backend:  http://localhost:8080"
echo ""
echo "Para apagar todo, presiona Ctrl+C en esta terminal."

wait
