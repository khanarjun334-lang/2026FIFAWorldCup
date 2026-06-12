# Development Readiness Scaffold Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Create the minimal repository, backend, frontend, Flyway, and OpenAPI artifacts required before v1.0 business development starts.

**Architecture:** The repository is split into `backend/` for the Spring Boot modular monolith, `frontend/` for the React/Vite application, and `docs/openapi/` for the initial API contract. Backend starts with a health endpoint and migration files only; frontend starts with static shell pages and a health-check client only.

**Tech Stack:** Java 21, Spring Boot 3.x, Maven, Flyway, MySQL 8.0, React 18, TypeScript, Vite, React Router, Zustand.

---

### Task 1: Repository Baseline

**Files:**
- Create: `.gitignore`
- Create: `README.md`

- [ ] **Step 1: Create repository hygiene files**

Add `.gitignore` with Java, Node, IDE, environment, and build output exclusions. Add `README.md` describing the repository layout and local prerequisites.

- [ ] **Step 2: Initialize Git**

Run: `git init -b main`
Expected: repository initialized on `main`.

### Task 2: Backend Skeleton

**Files:**
- Create: `backend/pom.xml`
- Create: `backend/src/main/java/com/worldcup/dataplatform/DataPlatformApplication.java`
- Create: `backend/src/main/java/com/worldcup/dataplatform/health/HealthController.java`
- Create: `backend/src/main/resources/application.yml`
- Create: `backend/src/test/java/com/worldcup/dataplatform/DataPlatformApplicationTests.java`

- [ ] **Step 1: Add Spring Boot Maven project**

Create a Java 21 Spring Boot 3.x project with web, actuator, validation, Flyway, MySQL, and springdoc OpenAPI dependencies.

- [ ] **Step 2: Add health endpoint**

Expose `GET /api/health` returning service status and application name.

- [ ] **Step 3: Verify backend**

Run with Java 21:
`$env:JAVA_HOME='D:\Java\JDK21'; $env:Path="$env:JAVA_HOME\bin;$env:Path"; mvn -f backend/pom.xml test`

Expected: tests pass.

### Task 3: Flyway Baseline

**Files:**
- Create: `backend/src/main/resources/db/migration/V1__baseline_schema.sql`
- Create: `backend/src/main/resources/db/migration/V2__seed_dictionaries.sql`
- Create: `backend/src/main/resources/db/migration/V3__analysis_reserved_schema.sql`

- [ ] **Step 1: Add v1.0 baseline migration**

Create core tables for competitions, teams, players, team players, matches, schedule items, facts, evidence sources, evidences, review tasks, publication snapshots, publication records, player profiles, sync jobs, audit logs, approvals, and projection tables.

- [ ] **Step 2: Add seed migration**

Create dictionary tables and seed status values, roles, permissions, source types, and sample competition data.

- [ ] **Step 3: Add v1.1 reserved migration**

Create `position_templates` and `comparison_reports` only in the reserved migration.

### Task 4: Frontend Skeleton

**Files:**
- Create: `frontend/package.json`
- Create: `frontend/tsconfig.json`
- Create: `frontend/tsconfig.node.json`
- Create: `frontend/vite.config.ts`
- Create: `frontend/index.html`
- Create: `frontend/src/main.tsx`
- Create: `frontend/src/App.tsx`
- Create: `frontend/src/api/client.ts`
- Create: `frontend/src/styles/app.css`

- [ ] **Step 1: Add React/Vite project**

Create a TypeScript Vite app with React Router and Zustand dependencies.

- [ ] **Step 2: Add v1.0 route shell**

Render only v1.0 routes and mark v1.1 pages as future expansion in the UI copy.

- [ ] **Step 3: Verify frontend**

Run:
`cd frontend; npm install; npm run build`

Expected: build succeeds.

### Task 5: OpenAPI Draft

**Files:**
- Create: `docs/openapi/openapi-v1.yaml`

- [ ] **Step 1: Add OpenAPI v1 draft**

Document the v1.0 public health, competition, team, player, match, search, admin, and internal endpoint skeletons from `api-contracts.md`.

- [ ] **Step 2: Check for v1.1 leakage**

Search for `/comparisons` in the OpenAPI draft.
Expected: no v1.1 comparison endpoints in `openapi-v1.yaml`.

### Task 6: Final Verification

**Files:**
- Verify: repository root

- [ ] **Step 1: Verify expected files exist**

Run:
`rg --files -g 'pom.xml' -g 'package.json' -g 'V*__*.sql' -g 'openapi*.yaml'`

Expected: backend, frontend, Flyway, and OpenAPI files are listed.

- [ ] **Step 2: Commit baseline if Git identity is available**

Run:
`git add .; git commit -m "chore: scaffold development readiness baseline"`

Expected: baseline commit exists, or report that Git identity must be configured.
