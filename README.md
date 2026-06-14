# 2026 FIFA World Cup Data Platform

This repository contains the documentation and initial engineering scaffold for the 2026 FIFA World Cup data platform.

## Current Status

As of 2026-06-13, the project has moved beyond the initial scaffold. The backend already implements core v1.0 governance modules for admin authentication, source management, sync jobs, facts, evidence, review tasks, approvals, publication snapshots, audit logs, public snapshots, and public player detail. The frontend remains a v1.0 route shell rather than a complete product UI.

Current project-management notes:

- Backend tests pass with Java 21.
- Frontend production build passes with Node.js 20 / npm 10.
- `docs/openapi/openapi-v1.yaml` is a draft and is currently behind the implemented backend controllers.
- The latest documentation and code audit record is `docs/project-audit-2026-06-13.md`.

## Structure

- `backend/` - Spring Boot modular monolith skeleton.
- `frontend/` - React + Vite frontend skeleton.
- `docs/README.md` - documentation index, source-of-truth map, and maintenance rules.
- `docs/openapi/` - OpenAPI draft generated from the API contract documents.
- `docs/project-audit-2026-06-13.md` - current project administration and code-review audit.
- `docs/superpowers/specs/` - product, architecture, API, DDL, UI, and readiness specs.
- `docs/ui-design/` - formal UI handoff documents.
- `docs/ui-concepts/` - UI image assets and historical visual references.
- `tools/` - local scripts used to generate concept assets.

## Local Prerequisites

- Java 21
- Maven 3.9+
- Node.js 20+
- npm 10+
- MySQL 8.0 for real Flyway execution

On this machine Java 21 is available at `D:\Java\JDK21`. If your default `JAVA_HOME` points to Java 8, set Java 21 for backend commands:

```powershell
$env:JAVA_HOME='D:\Java\JDK21'
$env:Path="$env:JAVA_HOME\bin;$env:Path"
```

## Backend

```powershell
mvn -f backend/pom.xml test
mvn -f backend/pom.xml spring-boot:run
```

Health endpoint:

```text
GET http://localhost:8080/api/health
```

## Frontend

```powershell
cd frontend
npm install
npm run dev
```

Production build check:

```powershell
npm run build
```

## Documentation Maintenance

Use `docs/README.md` as the documentation entry point. When implementation changes public or admin API behavior, update the matching source-of-truth document in the same change set. The OpenAPI draft should be regenerated or manually reconciled before it is used for client generation or external handoff.

## Scope Rule

v1.0 implements the core data governance loop and read-only public display. Comparison, position PK, bench impact analysis, complex monitoring reports, and workflow automation are v1.1 design reserves unless the readiness spec is updated.
