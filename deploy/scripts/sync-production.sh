#!/usr/bin/env bash
set -euo pipefail

BASE_DIR="${BASE_DIR:-/opt/worldcup}"
ENV_FILE="${BASE_DIR}/.env"
DEPLOY_SCRIPT="${BASE_DIR}/scripts/deploy.sh"

if [[ ! -f "$ENV_FILE" ]]; then
  echo "missing runtime env file: $ENV_FILE" >&2
  exit 1
fi

set -a
source "$ENV_FILE"
set +a

require_env() {
  local key="$1"
  if [[ -z "${!key:-}" ]]; then
    echo "missing required env key: $key" >&2
    exit 1
  fi
}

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

require_env "GITHUB_REPOSITORY_OWNER"
require_env "GITHUB_REPOSITORY_NAME"
require_env "GITHUB_TOKEN"
require_env "GHCR_USERNAME"
require_env "GHCR_TOKEN"

GITHUB_API_URL="${GITHUB_API_URL:-https://api.github.com}"
repo_owner_lc="$(printf '%s' "$GITHUB_REPOSITORY_OWNER" | tr '[:upper:]' '[:lower:]')"

production_sha="$(
  curl --retry 3 --retry-all-errors --retry-delay 3 -fsSL \
    -H "Authorization: Bearer ${GITHUB_TOKEN}" \
    -H "Accept: application/vnd.github+json" \
    -H "X-GitHub-Api-Version: 2022-11-28" \
    "${GITHUB_API_URL}/repos/${GITHUB_REPOSITORY_OWNER}/${GITHUB_REPOSITORY_NAME}/git/ref/heads/production" \
  | python3 -c 'import json,sys; print(json.load(sys.stdin)["object"]["sha"])'
)"

if [[ -z "$production_sha" ]]; then
  echo "failed to resolve origin/production sha" >&2
  exit 1
fi

if [[ "${RELEASE_COMMIT_SHA:-}" == "$production_sha" ]]; then
  echo "production commit already deployed: $production_sha"
  exit 0
fi

backend_image="ghcr.io/${repo_owner_lc}/fifaworldcup-backend:${production_sha}"
frontend_image="ghcr.io/${repo_owner_lc}/fifaworldcup-frontend:${production_sha}"
release_id="sha-$(printf '%s' "$production_sha" | cut -c1-12)"

printf '%s' "$GHCR_TOKEN" | retry 3 docker login "${GHCR_REGISTRY:-ghcr.io}" -u "$GHCR_USERNAME" --password-stdin
retry 3 docker manifest inspect "$backend_image" >/dev/null
retry 3 docker manifest inspect "$frontend_image" >/dev/null

"$DEPLOY_SCRIPT" "$backend_image" "$frontend_image" "$release_id"

python3 - "$ENV_FILE" "$production_sha" <<'PY'
import pathlib
import sys

path = pathlib.Path(sys.argv[1])
sha = sys.argv[2]
content = path.read_text(encoding="utf-8")
lines = content.splitlines()
updated = False
for idx, line in enumerate(lines):
    if line.startswith("RELEASE_COMMIT_SHA="):
        lines[idx] = f"RELEASE_COMMIT_SHA={sha}"
        updated = True
        break
if not updated:
    lines.append(f"RELEASE_COMMIT_SHA={sha}")
path.write_text("\n".join(lines) + "\n", encoding="utf-8")
PY

echo "production sync complete: $production_sha"
