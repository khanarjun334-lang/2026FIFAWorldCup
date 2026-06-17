#!/usr/bin/env bash
set -euo pipefail

BASE_DIR="${BASE_DIR:-/opt/worldcup}"
COMPOSE_FILE="${BASE_DIR}/compose/docker-compose.yml"
ENV_FILE="${BASE_DIR}/.env"
HEALTHCHECK_SCRIPT="${BASE_DIR}/scripts/healthcheck.sh"
BACKUP_SCRIPT="${BASE_DIR}/scripts/backup-mysql.sh"

BACKEND_IMAGE_ARG="${1:-${BACKEND_IMAGE:-}}"
FRONTEND_IMAGE_ARG="${2:-${FRONTEND_IMAGE:-}}"
RELEASE_ID_ARG="${3:-${RELEASE_ID:-manual}}"

if [[ -z "$BACKEND_IMAGE_ARG" || -z "$FRONTEND_IMAGE_ARG" ]]; then
  echo "backend and frontend image references are required" >&2
  exit 1
fi

if [[ ! -f "$COMPOSE_FILE" || ! -f "$ENV_FILE" ]]; then
  echo "missing compose assets under ${BASE_DIR}" >&2
  exit 1
fi

retry() {
  local attempts="$1"
  shift
  local n=1
  while true; do
    if "$@"; then
      return 0
    fi
    if (( n >= attempts )); then
      return 1
    fi
    sleep $(( n * 5 ))
    n=$(( n + 1 ))
  done
}

update_env_key() {
  local key="$1"
  local value="$2"
  if grep -q "^${key}=" "$ENV_FILE"; then
    sed -i "s|^${key}=.*|${key}=${value}|" "$ENV_FILE"
  else
    printf '%s=%s\n' "$key" "$value" >> "$ENV_FILE"
  fi
}

update_env_key "BACKEND_IMAGE" "$BACKEND_IMAGE_ARG"
update_env_key "FRONTEND_IMAGE" "$FRONTEND_IMAGE_ARG"
update_env_key "RELEASE_ID" "$RELEASE_ID_ARG"

if [[ -n "${GHCR_USERNAME:-}" ]]; then
  update_env_key "GHCR_USERNAME" "$GHCR_USERNAME"
fi

if [[ -n "${GHCR_TOKEN:-}" ]]; then
  update_env_key "GHCR_TOKEN" "$GHCR_TOKEN"
fi

set -a
source "$ENV_FILE"
set +a

if [[ -n "${GHCR_USERNAME:-}" && -n "${GHCR_TOKEN:-}" ]]; then
  printf '%s' "$GHCR_TOKEN" | retry 3 docker login "${GHCR_REGISTRY:-ghcr.io}" -u "$GHCR_USERNAME" --password-stdin
fi

if [[ -x "$BACKUP_SCRIPT" ]]; then
  "$BACKUP_SCRIPT"
fi

retry 3 docker pull "$BACKEND_IMAGE_ARG"
retry 3 docker pull "$FRONTEND_IMAGE_ARG"
docker compose --env-file "$ENV_FILE" -f "$COMPOSE_FILE" up -d --remove-orphans

if [[ -x "$HEALTHCHECK_SCRIPT" ]]; then
  "$HEALTHCHECK_SCRIPT"
fi

docker compose --env-file "$ENV_FILE" -f "$COMPOSE_FILE" ps
