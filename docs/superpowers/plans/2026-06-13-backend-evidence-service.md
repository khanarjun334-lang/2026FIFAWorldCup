# Backend Evidence Service Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Add the first backend evidence management service so facts can be linked to trusted sources and reviewers can inspect or mark conflicting evidence.

**Architecture:** Follow the existing Spring Boot + native MyBatis service pattern used by fact, source, rule, approval, and sync services. The service persists evidence records in the existing `evidences` table, validates referenced fact/source records through their services, stores optional raw payload as JSON, and records audit events for create and conflict-state changes.

**Tech Stack:** Java 21, Spring Boot, Spring MVC validation, native MyBatis XML mapper, Flyway permission migration, H2 test schema, JUnit 5, MockMvc.

---

### Task 1: RED Tests And Test Schema

**Files:**
- Modify: `backend/src/test/resources/sql/foundation-test-schema.sql`
- Create: `backend/src/test/java/com/worldcup/dataplatform/evidence/EvidenceServiceTests.java`
- Create: `backend/src/test/java/com/worldcup/dataplatform/evidence/EvidenceControllerTests.java`

- [ ] **Step 1: Add `evidences` to test schema**

Add columns from production V1: `fact_id`, `source_id`, `url`, `source_title`, `excerpt`, `snapshot_url`, `captured_at`, `reliability_score`, `is_conflict`, `raw_payload`, and timestamps.

- [ ] **Step 2: Seed evidence permissions**

Add `evidence:read` and `evidence:write` permissions to the test schema.

- [ ] **Step 3: Write service tests first**

Cover add evidence to a fact, raw payload round trip, source/fact validation, list by fact, conflict marking, missing evidence lookup, and audit creation.

- [ ] **Step 4: Write controller tests first**

Cover bearer-token requirement and the authenticated add, list-by-fact, detail, conflict-update flow.

- [ ] **Step 5: Run RED**

```powershell
$env:JAVA_HOME='D:\Java\JDK21'
$env:Path="$env:JAVA_HOME\bin;$env:Path"
mvn -f backend\pom.xml '-Dtest=EvidenceServiceTests' test
```

Expected: compile failure because the `evidence` package classes do not exist yet.

### Task 2: Persistence And DTOs

**Files:**
- Create: `backend/src/main/resources/db/migration/V9__evidence_management_permissions.sql`
- Create: `backend/src/main/java/com/worldcup/dataplatform/evidence/model/Evidence.java`
- Create: `backend/src/main/java/com/worldcup/dataplatform/evidence/mapper/EvidenceMapper.java`
- Create: `backend/src/main/resources/mapper/evidence/EvidenceMapper.xml`
- Create: `backend/src/main/java/com/worldcup/dataplatform/evidence/dto/EvidenceCreateRequest.java`
- Create: `backend/src/main/java/com/worldcup/dataplatform/evidence/dto/EvidenceConflictRequest.java`
- Create: `backend/src/main/java/com/worldcup/dataplatform/evidence/dto/EvidenceMutationContext.java`
- Create: `backend/src/main/java/com/worldcup/dataplatform/evidence/dto/EvidenceQuery.java`
- Create: `backend/src/main/java/com/worldcup/dataplatform/evidence/dto/EvidenceResponse.java`

- [ ] **Step 1: Add evidence permissions migration**

Add `evidence:read` and `evidence:write` with new permission IDs and grant them to `SUPER_ADMIN`.

- [ ] **Step 2: Create model and DTO records**

Persist `rawPayload` as `String`; accept and return `Object rawPayload` so API callers can use structured JSON.

- [ ] **Step 3: Create native MyBatis mapper**

Implement `insert`, `updateConflict`, `selectById`, `countByQuery`, and `selectPage` with optional filters for fact, source, conflict state, and keyword.

### Task 3: Service And Controller

**Files:**
- Create: `backend/src/main/java/com/worldcup/dataplatform/evidence/service/EvidenceService.java`
- Create: `backend/src/main/java/com/worldcup/dataplatform/evidence/controller/EvidenceController.java`

- [ ] **Step 1: Implement `EvidenceService`**

Validate required fields, require existing fact/source records, serialize raw payload, default `isConflict=false`, record audit actions `evidence:create` and `evidence:conflict:update`, and return missing evidence with `ErrorCode.NOT_FOUND`.

- [ ] **Step 2: Implement admin controller**

Expose:

```text
GET /api/admin/evidences
GET /api/admin/evidences/{evidenceId}
POST /api/admin/facts/{factId}/evidences
GET /api/admin/facts/{factId}/evidences
PUT /api/admin/evidences/{evidenceId}/conflict
```

Build mutation context from `AdminUserContext`, request IP, user agent, and `TraceIdHolder`.

### Task 4: Verification And Commit

**Files:**
- Verify all files above.

- [ ] **Step 1: Run focused tests**

```powershell
mvn -f backend\pom.xml '-Dtest=EvidenceServiceTests,EvidenceControllerTests' test
```

Expected: all evidence tests pass.

- [ ] **Step 2: Run backend regression suite**

```powershell
mvn -f backend\pom.xml test
```

Expected: all backend tests pass.

- [ ] **Step 3: Run migration check**

```powershell
mvn -f backend\pom.xml '-Dtest=EvidenceControllerTests' '-Dspring.flyway.enabled=true' test
```

Expected: V1 through V9 apply successfully in H2 MySQL mode.

- [ ] **Step 4: Run diff checks**

```powershell
rg -n ('TO' + 'DO|T' + 'BD|FIX' + 'ME') backend docs/superpowers/plans/2026-06-13-backend-evidence-service.md
git diff --check
```

Expected: no unfinished markers in edited files and no whitespace errors.

- [ ] **Step 5: Commit and push**

```powershell
git add backend docs/superpowers/plans/2026-06-13-backend-evidence-service.md
git commit -m "feat: add backend evidence service"
git push origin main
```
