# Branching Model

Last updated: 2026-06-16

This repository uses three long-lived GitHub branches plus immutable release tags.

## Long-Lived Branches

| Branch | Purpose | Who pushes here |
| --- | --- | --- |
| `develop` | Daily integration branch for backend, frontend, architecture, documentation, and audit work. | Engineers and Codex after review or task completion. |
| `production` | Current production branch. Deploy the latest accepted production version from here. | Maintainers only after `develop` is reviewed and accepted for release. |
| `main` | Operational rollback branch. Keep the previous production baseline here for quick branch-level rollback. | Maintainers only during release promotion or rollback preparation. |

Every production release must also create an immutable git tag on the exact deployed commit. Tags and commit SHAs are the canonical release identity. `main` is a convenience rollback branch, not the only rollback record.

## Working Rules

- New feature, fix, audit, and documentation work starts from `develop`.
- Temporary task branches may be used locally, but they should not remain on GitHub after their commits are integrated into `develop`.
- `production` is updated from `develop` only when the team decides the current state is release-ready.
- Before promoting a new release to `production`, move `main` to the previous `production` commit and create a release tag for the new target commit.
- If the latest production release must be rolled back, prefer redeploying the previous release tag or commit SHA. `main` remains available for fast operational rollback.
- If branch-level rollback is performed by moving `production` back to `main`, the repository policy must explicitly allow maintainers to use `git push --force-with-lease` on `production` or provide an equivalent administrator override.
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
4. Create an immutable release tag on the verified release commit.
5. Promote the verified `develop` commit to `production`.
6. If rollback is needed, redeploy the previous release tag or reset `production` back to `main`.

## Current Policy

- Default development target: `develop`
- Current production target: `production`
- Production rollback target: previous release tag first, `main` as branch fallback
- Deprecated branch names: `master`, `codex/*` on GitHub
