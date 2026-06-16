#!/usr/bin/env bash
set -euo pipefail

BASE_DIR="${BASE_DIR:-/opt/worldcup}"
COMPOSE_FILE="${BASE_DIR}/compose/docker-compose.yml"
ENV_FILE="${BASE_DIR}/.env"

if [[ ! -f "$COMPOSE_FILE" || ! -f "$ENV_FILE" ]]; then
  echo "missing compose or env file under ${BASE_DIR}" >&2
  exit 1
fi

set -a
source "$ENV_FILE"
set +a

wait_for_http() {
  local url="$1"
  local name="$2"
  local attempts="${3:-30}"
  local sleep_seconds="${4:-5}"

  for ((i = 1; i <= attempts; i++)); do
    if curl -fsS "$url" >/dev/null; then
      printf '%s is healthy: %s\n' "$name" "$url"
      return 0
    fi
    sleep "$sleep_seconds"
  done

  printf '%s failed health verification: %s\n' "$name" "$url" >&2
  return 1
}

wait_for_http "http://127.0.0.1/" "frontend"
wait_for_http "http://127.0.0.1/api/health" "backend"

docker compose --env-file "$ENV_FILE" -f "$COMPOSE_FILE" ps
docker compose --env-file "$ENV_FILE" -f "$COMPOSE_FILE" exec -T worldcup-mysql8 \
  mysqladmin ping -h 127.0.0.1 -uroot "-p${MYSQL_ROOT_PASSWORD}" --silent
docker compose --env-file "$ENV_FILE" -f "$COMPOSE_FILE" exec -T worldcup-redis7 \
  sh -lc 'redis-cli -a "$REDIS_PASSWORD" ping | grep PONG'

printf 'Release %s passed host checks\n' "${RELEASE_ID:-unknown}"
