# Branching Model

Last updated: 2026-06-16

This repository uses three long-lived GitHub branches.

## Long-Lived Branches

| Branch | Purpose | Who pushes here |
| --- | --- | --- |
| `develop` | Daily integration branch for backend, frontend, architecture, documentation, and audit work. | Engineers and Codex after review or task completion. |
| `production` | Current production branch. Deploy the latest accepted production version from here. | Maintainers only after `develop` is reviewed and accepted for release. |
| `main` | Backup production branch. Keep the previous production baseline here for rollback. | Maintainers only during release promotion or rollback preparation. |

## Working Rules

- New feature, fix, audit, and documentation work starts from `develop`.
- Temporary task branches may be used locally, but they should not remain on GitHub after their commits are integrated into `develop`.
- `production` is updated from `develop` only when the team decides the current state is release-ready.
- Before promoting a new release to `production`, move `main` to the previous `production` commit so rollback has a stable target.
- If the latest production release must be rolled back, restore `production` from `main`.
- Do not push new work to Gitee; GitHub `origin` is the active remote.
- Do not commit local secret files such as `github.txt`, `.env`, or generated runtime data.

## Role Ownership

- Architect: reviews cross-module boundaries and deployment impact before promotion to `production`.
- Backend engineer: owns backend implementation and backend tests on `develop`.
- Frontend engineer: owns frontend implementation and frontend tests on `develop`.
- Codex audit/documentation role: reviews uncommitted work, maintains project documents, commits approved documentation, and performs final GitHub push when requested.

## Release Flow

1. Merge reviewed work into `develop`.
2. Verify `develop` with the agreed backend, frontend, migration, and smoke checks.
3. Record the current `production` commit on `main`.
4. Promote the verified `develop` commit to `production`.
5. If rollback is needed, reset `production` back to `main`.

## Current Policy

- Default development target: `develop`
- Current production target: `production`
- Production rollback target: `main`
- Deprecated branch names: `master`, `codex/*` on GitHub
