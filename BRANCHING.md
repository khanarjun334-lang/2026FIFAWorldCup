# Branching Model

Last updated: 2026-06-16

This repository uses two long-lived GitHub branches.

## Long-Lived Branches

| Branch | Purpose | Who pushes here |
| --- | --- | --- |
| `develop` | Daily integration branch for backend, frontend, architecture, documentation, and audit work. | Engineers and Codex after review or task completion. |
| `production` | Stable branch for release-ready code and deployment baselines. | Maintainers only after `develop` is reviewed and accepted for release. |

## Working Rules

- New feature, fix, audit, and documentation work starts from `develop`.
- Temporary task branches may be used locally, but they should not remain on GitHub after their commits are integrated into `develop`.
- `production` is updated from `develop` only when the team decides the current state is release-ready.
- Do not push new work to Gitee; GitHub `origin` is the active remote.
- Do not commit local secret files such as `github.txt`, `.env`, or generated runtime data.

## Role Ownership

- Architect: reviews cross-module boundaries and deployment impact before promotion to `production`.
- Backend engineer: owns backend implementation and backend tests on `develop`.
- Frontend engineer: owns frontend implementation and frontend tests on `develop`.
- Codex audit/documentation role: reviews uncommitted work, maintains project documents, commits approved documentation, and performs final GitHub push when requested.

## Current Policy

- Default development target: `develop`
- Production target: `production`
- Deprecated branch names: `main`, `master`, `codex/*` on GitHub
