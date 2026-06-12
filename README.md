# 2026 FIFA World Cup Data Platform

This repository contains the documentation and initial engineering scaffold for the 2026 FIFA World Cup data platform.

## Current Status

The project is in the v1.0 development readiness stage. The first engineering goal is to establish the baseline repository, backend skeleton, frontend skeleton, Flyway migrations, and OpenAPI draft before implementing business workflows.

## Structure

- `backend/` - Spring Boot modular monolith skeleton.
- `frontend/` - React + Vite frontend skeleton.
- `docs/openapi/` - OpenAPI draft generated from the API contract documents.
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

## Scope Rule

v1.0 implements the core data governance loop and read-only public display. Comparison, position PK, bench impact analysis, complex monitoring reports, and workflow automation are v1.1 design reserves unless the readiness spec is updated.
