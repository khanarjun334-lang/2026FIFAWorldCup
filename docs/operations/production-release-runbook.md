# Production Release Runbook

Last updated: 2026-06-16

## Scope

This runbook covers the first CI/CD operating flow for the World Cup project:

- `develop` validation
- `production` image publication
- server-side production sync
- `main` branch fallback
- release tag rollback
- production host bootstrap at `101.43.117.17`

## Branch Roles

- `develop`: integration and validation
- `production`: current live deployment branch
- `main`: previous production baseline for fast branch-level fallback

Release tags and commit SHAs remain the canonical release identity.

## One-Time Setup

### 1. Prepare the production host

Deployment assets are copied to `/opt/worldcup` and the host is initialized by:

```bash
/opt/worldcup/scripts/bootstrap-host.sh
```

Bootstrap creates:

- `/opt/worldcup/compose`
- `/opt/worldcup/scripts`
- `/opt/worldcup/data`
- `/opt/worldcup/backups/mysql`
- `/opt/worldcup/.env`

### 2. Confirm server runtime secrets

Server-only secrets live in:

```text
/opt/worldcup/.env
```

Do not commit that file.

Required server keys:

- `GHCR_USERNAME`
- `GHCR_TOKEN`
- `GITHUB_REPOSITORY_OWNER`
- `GITHUB_REPOSITORY_NAME`
- `GITHUB_TOKEN`

### 3. Install the server sync timer

The host polls GitHub for the latest `production` commit and deploys the matching image tags.

Install and enable:

```bash
sudo /opt/worldcup/scripts/install-sync-timer.sh
```

Verify:

```bash
systemctl status --no-pager worldcup-sync.timer
systemctl status --no-pager worldcup-sync.service
```

## Automatic Flow

### Develop CI

Trigger:

- push to `develop`
- pull request targeting `develop`

Checks:

- `mvn -f backend/pom.xml test`
- `npm ci`
- `npm run build`
- `npm run test:run`

### Production CD

Trigger:

- push to `production`
- manual `workflow_dispatch`

The deployment workflow:

1. checks out the target ref
2. builds backend and frontend images
3. pushes them to GHCR with commit SHA and `production` tags
4. records immutable digests in the workflow summary
5. exits

Deployment to the cloud host is performed by the server-side sync timer, not by GitHub Actions SSH.

Concurrency is serialized by the workflow-level `production-deploy` group.

### Server-side production sync

The host runs `worldcup-sync.timer` every minute.

Each run:

1. reads the latest `production` branch SHA from the GitHub API
2. compares it with `RELEASE_COMMIT_SHA` in `/opt/worldcup/.env`
3. if unchanged, exits
4. if changed, resolves:
   - `ghcr.io/jinq60/fifaworldcup-backend:<sha>`
   - `ghcr.io/jinq60/fifaworldcup-frontend:<sha>`
5. performs a MySQL backup when MySQL already exists
6. pulls the backend and frontend images directly with retry
7. runs `docker compose up -d --remove-orphans`
8. verifies `http://127.0.0.1/` and `http://127.0.0.1/api/health`
9. writes the deployed SHA back into `RELEASE_COMMIT_SHA`

## Standard Release

Use the release helper from a local clone:

```powershell
.\scripts\release-to-production.ps1 -ReleaseTag "release-2026-06-16-01"
```

The helper performs:

1. fetch `origin`
2. resolve `origin/production`
3. resolve `origin/develop`
4. move local `main` to the current `origin/production` commit
5. create the immutable release tag on `origin/develop`
6. push `main`
7. push the release tag
8. force-push the verified `develop` commit to `production` with `--force-with-lease`

That final push triggers image publication, then the server sync timer deploys the new SHA automatically.

## Rollback Options

### Preferred rollback: redeploy a release tag

Run the `Production Release` workflow manually and set:

- `git_ref` to the previous release tag
- optional `release_id` such as `rollback-release-2026-06-16-01`

This republishes the known-good image tags. The server sync timer then deploys that release SHA.

### Fast branch fallback: move `production` back to `main`

```powershell
.\scripts\rollback-production-to-main.ps1
```

The rollback helper:

1. fetches `origin`
2. tags the current `origin/production` commit as `rollback-source-<timestamp>`
3. force-pushes `origin/main` to `production` with `--force-with-lease`

That push triggers image publication for the old baseline, and the server sync timer redeploys it.

## Database Backup Policy

`deploy.sh` calls `backup-mysql.sh` before `docker compose up` when the MySQL container already exists.

Backup location:

```text
/opt/worldcup/backups/mysql
```

Rules:

- do not ship destructive Flyway changes in a single release
- keep schema changes backward compatible with the previous production version
- review backup artifacts before high-risk releases

## Manual Host Checks

On the server:

```bash
sudo /opt/worldcup/scripts/healthcheck.sh
sudo docker compose --env-file /opt/worldcup/.env -f /opt/worldcup/compose/docker-compose.yml ps
curl http://127.0.0.1/
curl http://127.0.0.1/api/health
```

## Production Asset Inventory

Repository-side CI/CD assets:

- `.github/workflows/develop-ci.yml`
- `.github/workflows/production-deploy.yml`
- `backend/Dockerfile`
- `frontend/Dockerfile`
- `deploy/docker-compose.yml`
- `deploy/nginx.conf`
- `deploy/.env.example`
- `deploy/scripts/*.sh`
- `deploy/systemd/*.service`
- `deploy/systemd/*.timer`
- `scripts/release-to-production.ps1`
- `scripts/rollback-production-to-main.ps1`
- `scripts/set-github-actions-secrets.ps1`

Server-side runtime assets:

- `/opt/worldcup/.env`
- `/opt/worldcup/compose/docker-compose.yml`
- `/opt/worldcup/compose/nginx.conf`
- `/opt/worldcup/scripts/*.sh`
- `/opt/worldcup/data/*`
- `/opt/worldcup/backups/mysql/*`
