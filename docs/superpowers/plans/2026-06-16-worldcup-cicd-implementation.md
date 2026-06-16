# 2026 FIFA World Cup CI/CD Implementation Plan

Last updated: 2026-06-16

## Scope

Implement the first production-ready CI/CD path for the World Cup project without touching backend or frontend business logic. This round is limited to:

- GitHub Actions workflows
- Docker build assets
- production compose and deployment scripts
- server bootstrap and rollout helpers
- release and rollback operator scripts
- operations documentation

## Constraints

- Keep all existing uncommitted engineer changes untouched.
- Stage and commit only CI/CD files created for this task.
- Use immutable release identity in deployment flow:
  - release tag
  - commit SHA
  - image digest when available
- Keep `main` only as the fast rollback branch, not the canonical release record.

## Planned Files

### Repository automation

- `.github/workflows/develop-ci.yml`
- `.github/workflows/production-deploy.yml`

### Container build

- `backend/Dockerfile`
- `frontend/Dockerfile`

### Deployment assets

- `deploy/docker-compose.yml`
- `deploy/nginx.conf`
- `deploy/.env.production.example`
- `deploy/scripts/bootstrap-host.sh`
- `deploy/scripts/deploy.sh`
- `deploy/scripts/healthcheck.sh`
- `deploy/scripts/cleanup-old-city-partner.sh`
- `deploy/scripts/sync-production.sh`
- `deploy/scripts/install-sync-timer.sh`
- `deploy/systemd/worldcup-sync.service`
- `deploy/systemd/worldcup-sync.timer`

### Operator scripts

- `scripts/release-to-production.ps1`
- `scripts/rollback-production-to-main.ps1`
- `scripts/set-github-actions-secrets.ps1`

### Operations documentation

- `docs/operations/production-release-runbook.md`

## Execution Order

1. add Dockerfiles for backend and frontend
2. add production compose, nginx, and server scripts
3. add GitHub Actions CI and CD workflows
4. add operator release, rollback, and secret setup scripts
5. bootstrap `/opt/worldcup` on `101.43.117.17`
6. verify local workflow syntax and compose rendering
7. configure the server pull-based deployment timer and runtime secrets
8. push only the CI/CD changes to `develop`

## Verification Targets

### Local

- `mvn -f backend/pom.xml test`
- `npm ci` and `npm run build` in `frontend`
- `npm run test:run` in `frontend`
- `docker build` for backend image
- `docker build` for frontend image
- `docker compose -f deploy/docker-compose.yml config`

### Server

- `/opt/worldcup/scripts/bootstrap-host.sh`
- `/opt/worldcup/scripts/deploy.sh <backend-image> <frontend-image> <release-id>`
- `/opt/worldcup/scripts/sync-production.sh`
- `curl http://127.0.0.1/api/health`
- `curl http://127.0.0.1/`
- `docker compose -f /opt/worldcup/compose/docker-compose.yml ps`

## Open Items

- Server runtime `.env` must be generated on-host and must not be committed.
- GHCR and GitHub API credentials stored on the server must be validated against the token in `github.txt`.
- The server poll interval should stay at one minute unless the team later installs a webhook receiver.
