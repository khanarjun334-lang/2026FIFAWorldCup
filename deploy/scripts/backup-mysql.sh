#!/usr/bin/env bash
set -euo pipefail

BASE_DIR="${BASE_DIR:-/opt/worldcup}"
COMPOSE_FILE="${BASE_DIR}/compose/docker-compose.yml"
ENV_FILE="${BASE_DIR}/.env"
BACKUP_DIR="${BASE_DIR}/backups/mysql"

if [[ ! -f "$COMPOSE_FILE" || ! -f "$ENV_FILE" ]]; then
  echo "missing compose or env file under ${BASE_DIR}" >&2
  exit 1
fi

set -a
source "$ENV_FILE"
set +a

mkdir -p "$BACKUP_DIR"

if ! docker compose --env-file "$ENV_FILE" -f "$COMPOSE_FILE" ps --status running --services | grep -Fxq worldcup-mysql8; then
  echo "MySQL container is not running yet; skipping pre-deploy backup"
  exit 0
fi

timestamp="$(date -u +%Y%m%dT%H%M%SZ)"
archive_path="${BACKUP_DIR}/${timestamp}-${RELEASE_ID:-manual}.sql.gz"

docker compose --env-file "$ENV_FILE" -f "$COMPOSE_FILE" exec -T worldcup-mysql8 \
  mysqldump -uroot "-p${MYSQL_ROOT_PASSWORD}" --single-transaction --quick --databases "${MYSQL_DATABASE}" \
  | gzip -9 > "$archive_path"

printf 'MySQL backup created: %s\n' "$archive_path"
