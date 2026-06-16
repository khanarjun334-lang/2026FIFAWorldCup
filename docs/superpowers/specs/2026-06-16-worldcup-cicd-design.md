# 2026 FIFA World Cup CI/CD Design

Last updated: 2026-06-16

## Goal

Build a production-ready CI/CD path for the 2026 FIFA World Cup project using the agreed branch model:

- `develop`: integration and verification branch
- `production`: current live branch
- `main`: operational rollback branch for fast branch-level fallback

Immutable release tags and commit SHAs are the canonical release identity. `main` is an operational rollback aid, not the only release record.

The pipeline must:

1. validate every change merged into `develop`
2. deploy every accepted `production` push to the cloud server at `101.43.117.17`
3. allow rollback by redeploying a previous release tag or by restoring `production` from `main`
4. avoid storing secrets in git

## Current Context

### Repository

- Backend is a single Spring Boot 3.3 executable jar built by Maven with Java 21.
- Frontend is a React + Vite static build.
- There is no existing Dockerfile, no deployment compose file, and no GitHub Actions workflow.
- Backend runtime configuration already supports environment injection through `application.yml` for database and internal auth secrets.
- Frontend API client uses relative `/api/*` paths, so reverse proxy deployment is the cleanest production shape.

### Server

Read-only verification against `101.43.117.17` confirmed:

- OS: Ubuntu 24.04.4 LTS
- Docker: 29.4.2
- Docker Compose: v5.1.3
- SSH access works through the existing local private key `C:\Users\Penryn\.ssh\JinQ60.pem`
- Initial inspection found the abandoned `city-partner` stack filling the host and blocking new deployment work
- Cleanup has been completed: Docker runtime is empty and root disk is now `18%` used with about `31G` free

The server is now in a valid baseline state for the World Cup deployment.

## Recommended Architecture

Use GitHub Actions for CI and image publishing, GitHub Container Registry for runtime artifacts, and SSH + Docker Compose on the server for deployment.

### Why this design

- It fits the current server state: Docker is already installed and working.
- It avoids compiling on the production host.
- It keeps production deployment deterministic by shipping immutable container images.
- It matches the current branch model cleanly:
  - `develop` runs validation only
  - `production` triggers deployment
  - `main` acts as the operational rollback branch
  - release tags and commit SHAs act as the immutable rollback identity

## Branch And Release Model

### Daily development

- Engineers work from `develop`
- Pull requests target `develop`
- CI runs on `develop` pushes and pull requests
- No server deployment happens from `develop`

### Release promotion

Release promotion is a git operation, not a server-side git pull from `develop`.

1. Verify `develop`
2. Move `main` to the current `production` commit
3. Create an immutable release tag on the approved release commit
4. Move `production` to the approved `develop` commit
5. Push `main`
6. Push the new release tag
7. Push `production`
8. GitHub Actions deploys the new `production` commit automatically

### Rollback

Rollback is also a git operation:

1. Preferred rollback: redeploy the previous release tag or exact commit SHA
2. Fast operational rollback: move `production` back to `main`
3. Push `production`
4. GitHub Actions redeploys that old commit automatically

This design intentionally treats `production` as the only branch the server cares about.

### Branch protection requirement

If branch-level rollback is kept as an operational option, repository policy must explicitly allow release maintainers to run `git push --force-with-lease` against `production` or provide an equivalent administrator override.

If the team later forbids all history rewrites on `production`, rollback must use release tags or a manual redeploy workflow instead of branch overwrite.

## CI Workflow

Add `.github/workflows/develop-ci.yml`.

### Trigger

- push to `develop`
- pull request targeting `develop`

### Jobs

#### Backend validation

- checkout
- setup Java 21
- cache Maven dependencies
- run `mvn -f backend/pom.xml test`

#### Frontend validation

- checkout
- setup Node 20
- cache npm
- run `npm ci` in `frontend`
- run `npm run build`
- run `npm run test:run`

### CI output

The `develop` workflow does not publish images and does not SSH to the server. Its only job is to reject broken changes before release promotion.

## CD Workflow

Add `.github/workflows/production-deploy.yml`.

### Trigger

- push to `production`
- optional manual `workflow_dispatch`

### Concurrency

The production deployment workflow must serialize releases:

```yaml
concurrency:
  group: production-deploy
  cancel-in-progress: false
```

This prevents overlapping deployments when `production` receives multiple pushes close together.

### Jobs

#### Build and publish images

- checkout the `production` commit
- login to GHCR
- build backend image
- build frontend image
- push both images tagged with:
  - commit SHA
  - `production`
- capture the resulting image digests in workflow output or deployment metadata

#### Deploy to server

- use SSH from GitHub Actions
- connect to `101.43.117.17`
- login to GHCR on the server using a read-only package token
- update immutable runtime image references in `.env` using the release commit SHA
- run `docker compose pull`
- run `docker compose up -d --remove-orphans`
- verify health endpoints

### Deployment policy

Only the `production` workflow is allowed to deploy to the server.

### Runtime image selection rule

The server must not rely on the mutable `production` tag as the only deployment selector.

- preferred long-term selector: image digest
- acceptable first-iteration selector: commit SHA tag
- convenience-only tag: `production`

## Container Layout

The production stack should live under `/opt/worldcup`.

### Directory layout

```text
/opt/worldcup
  /compose
    docker-compose.yml
    nginx.conf
  /.env
  /scripts
    deploy.sh
    healthcheck.sh
    cleanup-old-city-partner.sh
```

### Runtime services

The stack should use one docker compose file with these services:

- `worldcup-mysql8`
- `worldcup-redis7`
- `worldcup-minio`
- `worldcup-rabbitmq` as reserved dependency
- `worldcup-backend`
- `worldcup-frontend`

### Exposure model

- `worldcup-frontend` exposes `80:80`
- backend stays internal to Docker network
- Nginx serves frontend static files and proxies `/api/*` to backend
- MySQL, Redis, MinIO, and RabbitMQ should not be exposed publicly by default
- if admin access is needed later, bind those ports to `127.0.0.1` only

## Application Runtime Rules

### Backend

Backend container reads secrets from environment:

- `DB_URL`
- `DB_USERNAME`
- `DB_PASSWORD`
- `FLYWAY_ENABLED=true`
- `DEFAULT_ADMIN_ENABLED=false`
- `DEFAULT_ADMIN_CHECK_ON_STARTUP=true`
- `INTERNAL_AUTH_TOKEN`
- `INTERNAL_SIGNATURE_SECRET`

The production profile must not run with the fixed local default admin.

### Frontend

Frontend container is a static build served by Nginx.

Because frontend code already calls relative `/api/*`, no frontend runtime API URL injection is required for the first production version.

## Database Release Rules

Application rollback does not imply database rollback. Production release rules must treat Flyway changes as compatibility-sensitive.

### Migration compatibility policy

- Production Flyway migrations must remain backward compatible with the immediately previous production application version.
- Destructive schema changes such as dropping columns, renaming columns, incompatible type changes, or deleting tables must use staged rollout rather than a single-step migration.
- During the release window, both the current production application and the previous production application must be able to start against the migrated schema.

### Backup rule

- If a release includes Flyway or schema-impacting changes, back up the production database before deploying the new `production` commit.
- If no verified backup or snapshot exists, the production deployment must stop.

### Recommended schema rollout shape

1. deploy additive schema changes first
2. deploy application code that can handle both old and new schema
3. verify production behavior
4. remove obsolete schema only in a later release

## Secrets Model

### GitHub Secrets

Store these in the GitHub repository or environment secrets:

- `GHCR_USERNAME`
- `GHCR_TOKEN`
- `PROD_SSH_HOST`
- `PROD_SSH_PORT`
- `PROD_SSH_USER`
- `PROD_SSH_PRIVATE_KEY`

Optional:

- `PROD_SSH_KNOWN_HOSTS`

### Server-only secrets

Store these in `/opt/worldcup/.env` on the server and never in git:

- MySQL credentials
- Redis password
- MinIO root credentials
- RabbitMQ credentials
- backend internal auth secrets
- GHCR pull credentials if server-side login is persistent

### Security note

Do not upload the local operator key `C:\Users\Penryn\.ssh\JinQ60.pem` to the repository. For GitHub Actions, create or reuse a dedicated deploy key entry on the server rather than copying an operator workstation key without review.

## Server Cleanup Plan

The abandoned city-partner workload has already been removed from the host. This section records the cleanup boundary that was applied.

### Remove abandoned application workload

Remove the old city-partner runtime:

- stop and remove `cp_*` application containers
- remove old city-partner images
- remove the old city-partner deployment directory under `/opt/container-stacks/city-partner-platform`

### Remove stale backups

Review and delete old backup directories under `/home/ubuntu/redeploy-backups` because the user explicitly approved clearing the old project.

### Keep host foundations

Do not remove:

- Ubuntu OS
- Docker engine
- Docker Compose
- SSH service

Optional keep-or-remove items:

- `portainer`
- `hermes-agent`

They are not required for the world cup deployment. They may be removed if the goal is a fully dedicated host, but they are not blockers once disk space is recovered.

## Health Verification

Deployment succeeds only if these checks pass:

- backend health endpoint responds successfully
- frontend root page responds successfully
- compose reports all required services as running
- MySQL responds inside Docker network
- Redis responds inside Docker network

Recommended checks:

- `curl http://127.0.0.1/api/health`
- `curl http://127.0.0.1/`
- `docker compose ps`
- container-local `mysqladmin ping`
- container-local `redis-cli ping`

## Rollback Behavior

Rollback is release-driven, not manual server surgery.

1. every production release has an immutable release tag and a release commit SHA
2. `main` points to the previous production baseline for fast branch-level rollback
3. preferred rollback is redeploying the previous release tag or exact commit SHA
4. fast branch fallback is moving `production` back to `main`
5. push `production`
6. the production workflow redeploys that old version automatically

This keeps rollback auditable and avoids ad hoc commands on the server.

## Files To Add In Implementation

Repository changes expected from implementation:

- `.github/workflows/develop-ci.yml`
- `.github/workflows/production-deploy.yml`
- `backend/Dockerfile`
- `frontend/Dockerfile`
- `deploy/docker-compose.yml`
- `deploy/nginx.conf`
- `deploy/scripts/deploy.sh`
- `deploy/scripts/healthcheck.sh`
- `deploy/scripts/cleanup-old-city-partner.sh`
- `scripts/release-to-production.ps1`
- `scripts/rollback-production-to-main.ps1`
- `docs/operations/production-release-runbook.md`

## Non-Goals For This First Iteration

- Kubernetes
- blue/green deployment
- canary release
- automatic database backup orchestration
- automatic TLS and domain provisioning
- staging environment on a second host

These can be added later, but they are not required to get a reliable first production pipeline.

## Acceptance Criteria

The CI/CD work is complete when:

1. a push to `develop` runs backend and frontend verification automatically
2. a push to `production` builds images and deploys the stack to `101.43.117.17`
3. the production host serves the frontend and backend successfully
4. the old city-partner stack is removed and enough disk space is recovered
5. a rollback from a previous release tag or from `main` to `production` successfully redeploys the previous release
