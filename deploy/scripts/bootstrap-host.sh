#!/usr/bin/env bash
set -euo pipefail

BASE_DIR="${BASE_DIR:-/opt/worldcup}"
COMPOSE_DIR="${BASE_DIR}/compose"
SCRIPTS_DIR="${BASE_DIR}/scripts"
SYSTEMD_DIR="${BASE_DIR}/systemd"
DATA_DIR="${BASE_DIR}/data"
BACKUP_DIR="${BASE_DIR}/backups/mysql"
ENV_FILE="${BASE_DIR}/.env"

umask 077

random_hex() {
  openssl rand -hex "$1"
}

ensure_directory() {
  install -d -m 750 "$1"
}

ensure_env_key() {
  local key="$1"
  local value="$2"
  if grep -q "^${key}=" "$ENV_FILE"; then
    return
  fi
  printf '%s=%s\n' "$key" "$value" >> "$ENV_FILE"
}

ensure_directory "$BASE_DIR"
ensure_directory "$COMPOSE_DIR"
ensure_directory "$SCRIPTS_DIR"
ensure_directory "$SYSTEMD_DIR"
ensure_directory "$DATA_DIR"
ensure_directory "${BASE_DIR}/backups"
ensure_directory "$BACKUP_DIR"
ensure_directory "${DATA_DIR}/mysql"
ensure_directory "${DATA_DIR}/redis"
ensure_directory "${DATA_DIR}/minio"
ensure_directory "${DATA_DIR}/rabbitmq"

if [[ ! -f "$ENV_FILE" ]]; then
  cat > "$ENV_FILE" <<EOF
COMPOSE_PROJECT_NAME=worldcup
MYSQL_IMAGE=mysql:8.4
MYSQL_DATABASE=worldcup
MYSQL_USER=worldcup
MYSQL_PASSWORD=$(random_hex 18)
MYSQL_ROOT_PASSWORD=$(random_hex 24)
REDIS_IMAGE=redis:7.4-alpine
REDIS_PASSWORD=$(random_hex 18)
MINIO_IMAGE=minio/minio:latest
MINIO_ROOT_USER=worldcupminio
MINIO_ROOT_PASSWORD=$(random_hex 24)
MINIO_BUCKET_EVIDENCE=worldcup-evidence
MINIO_BUCKET_PUBLIC_ASSETS=worldcup-public-assets
MINIO_BUCKET_SNAPSHOTS=worldcup-snapshots
RABBITMQ_IMAGE=rabbitmq:3.13-management
RABBITMQ_DEFAULT_USER=worldcup
RABBITMQ_DEFAULT_PASS=$(random_hex 18)
DB_URL=jdbc:mysql://worldcup-mysql8:3306/worldcup?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
DB_USERNAME=worldcup
DB_PASSWORD=
FLYWAY_ENABLED=true
DEFAULT_ADMIN_ENABLED=false
DEFAULT_ADMIN_CHECK_ON_STARTUP=true
INTERNAL_AUTH_TOKEN=$(random_hex 32)
INTERNAL_SIGNATURE_SECRET=$(random_hex 32)
INTERNAL_SIGNATURE_TIMESTAMP_SKEW_SECONDS=300
BACKEND_IMAGE=ghcr.io/jinq60/fifaworldcup-backend:bootstrap
FRONTEND_IMAGE=ghcr.io/jinq60/fifaworldcup-frontend:bootstrap
RELEASE_ID=bootstrap
RELEASE_COMMIT_SHA=
GHCR_REGISTRY=ghcr.io
GHCR_USERNAME=
GHCR_TOKEN=
GITHUB_API_URL=https://api.github.com
GITHUB_REPOSITORY_OWNER=jinq60
GITHUB_REPOSITORY_NAME=FIFAWorldCup
GITHUB_TOKEN=
EOF
fi

source "$ENV_FILE"

if [[ -z "${DB_PASSWORD:-}" ]]; then
  python3 - "$ENV_FILE" "$MYSQL_PASSWORD" <<'PY'
import pathlib
import sys

path = pathlib.Path(sys.argv[1])
mysql_password = sys.argv[2]
content = path.read_text(encoding="utf-8")
if "DB_PASSWORD=" in content:
    content = content.replace("DB_PASSWORD=\n", f"DB_PASSWORD={mysql_password}\n")
path.write_text(content, encoding="utf-8")
PY
fi

ensure_env_key "MYSQL_IMAGE" "mysql:8.4"
ensure_env_key "REDIS_IMAGE" "redis:7.4-alpine"
ensure_env_key "MINIO_IMAGE" "minio/minio:latest"
ensure_env_key "RABBITMQ_IMAGE" "rabbitmq:3.13-management"
ensure_env_key "MINIO_BUCKET_EVIDENCE" "worldcup-evidence"
ensure_env_key "MINIO_BUCKET_PUBLIC_ASSETS" "worldcup-public-assets"
ensure_env_key "MINIO_BUCKET_SNAPSHOTS" "worldcup-snapshots"
ensure_env_key "FLYWAY_ENABLED" "true"
ensure_env_key "DEFAULT_ADMIN_ENABLED" "false"
ensure_env_key "DEFAULT_ADMIN_CHECK_ON_STARTUP" "true"
ensure_env_key "INTERNAL_SIGNATURE_TIMESTAMP_SKEW_SECONDS" "300"
ensure_env_key "GHCR_REGISTRY" "ghcr.io"
ensure_env_key "GITHUB_API_URL" "https://api.github.com"
ensure_env_key "GITHUB_REPOSITORY_OWNER" "jinq60"
ensure_env_key "GITHUB_REPOSITORY_NAME" "FIFAWorldCup"

chmod 600 "$ENV_FILE"

printf 'Host bootstrap complete: %s\n' "$BASE_DIR"
