# Backend Fact Service Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Add the first backend fact management service so structured facts can be created, queried, inspected, and moved through review/publish states.

**Architecture:** Use the existing Spring Boot + native MyBatis pattern from source, approval, rule, and sync services. The service persists JSON fact values in the existing `facts` table, returns parsed JSON at API boundaries, validates review/publish states through dictionaries, and writes audit logs for create and state changes.

**Tech Stack:** Java 21, Spring Boot, Spring MVC validation, native MyBatis XML mapper, Flyway permission migration, H2 test schema, JUnit 5, MockMvc.

---

### Task 1: RED Tests And Test Schema

**Files:**
- Modify: `backend/src/test/resources/sql/foundation-test-schema.sql`
- Create: `backend/src/test/java/com/worldcup/dataplatform/fact/FactServiceTests.java`
- Create: `backend/src/test/java/com/worldcup/dataplatform/fact/FactControllerTests.java`

- [ ] **Step 1: Add `facts` to test schema**

Add the same core columns from production V1: `entity_type`, `entity_id`, `fact_key`, `value_type`, `value_json`, `effective_at`, `source_hash`, `version_parent_id`, `confidence`, `review_state`, `publish_state`, `current_version`, `summary`, timestamps, and `deleted_at`.

- [ ] **Step 2: Seed fact dictionaries and permissions**

Add `review_state` values `PENDING`, `APPROVED`, `REJECTED`; add `publish_state` values `DRAFT`, `PUBLISHED`; add `fact:read` and `fact:write` permissions to the test schema.

- [ ] **Step 3: Write service tests first**

Cover fact creation with default states, JSON round trip, audit creation, filtered list query, valid state update, invalid state rejection, and missing fact lookup.

- [ ] **Step 4: Write controller tests first**

Cover bearer-token requirement and the authenticated create, detail, list, state-update flow.

- [ ] **Step 5: Run RED**

```powershell
$env:JAVA_HOME='D:\Java\JDK21'
$env:Path="$env:JAVA_HOME\bin;$env:Path"
mvn -f backend\pom.xml '-Dtest=FactServiceTests' test
```

Expected: compile failure because the `fact` package classes do not exist yet.

### Task 2: Persistence And DTOs

**Files:**
- Create: `backend/src/main/resources/db/migration/V8__fact_management_permissions.sql`
- Create: `backend/src/main/java/com/worldcup/dataplatform/fact/model/Fact.java`
- Create: `backend/src/main/java/com/worldcup/dataplatform/fact/mapper/FactMapper.java`
- Create: `backend/src/main/resources/mapper/fact/FactMapper.xml`
- Create: `backend/src/main/java/com/worldcup/dataplatform/fact/dto/FactCreateRequest.java`
- Create: `backend/src/main/java/com/worldcup/dataplatform/fact/dto/FactStateUpdateRequest.java`
- Create: `backend/src/main/java/com/worldcup/dataplatform/fact/dto/FactMutationContext.java`
- Create: `backend/src/main/java/com/worldcup/dataplatform/fact/dto/FactQuery.java`
- Create: `backend/src/main/java/com/worldcup/dataplatform/fact/dto/FactResponse.java`

- [ ] **Step 1: Add fact permissions migration**

Add `fact:read` and `fact:write` with new permission IDs and grant them to `SUPER_ADMIN`.

- [ ] **Step 2: Create model and DTO records**

Persist `valueJson` as `String`; accept and return `Object valueJson` so API callers can use JSON objects.

- [ ] **Step 3: Create native MyBatis mapper**

Implement `insert`, `updateState`, `selectById`, `countByQuery`, and `selectPage` with optional filters for entity, fact key, review state, publish state, and keyword.

### Task 3: Service And Controller

**Files:**
- Create: `backend/src/main/java/com/worldcup/dataplatform/fact/service/FactService.java`
- Create: `backend/src/main/java/com/worldcup/dataplatform/fact/controller/FactController.java`

- [ ] **Step 1: Implement `FactService`**

Validate required fact fields, serialize JSON values, set default `reviewState=PENDING`, `publishState=DRAFT`, `currentVersion=1`, validate state updates through `DictionaryService`, return missing facts with `ErrorCode.NOT_FOUND`, and record audit actions `fact:create` and `fact:state:update`.

- [ ] **Step 2: Implement admin controller**

Expose:

```text
GET /api/admin/facts
GET /api/admin/facts/{factId}
POST /api/admin/facts
PUT /api/admin/facts/{factId}/state
```

Build mutation context from `AdminUserContext`, request IP, user agent, and `TraceIdHolder`.

### Task 4: Verification And Commit

**Files:**
- Verify all files above.

- [ ] **Step 1: Run focused tests**

```powershell
mvn -f backend\pom.xml '-Dtest=FactServiceTests,FactControllerTests' test
```

Expected: all fact tests pass.

- [ ] **Step 2: Run backend regression suite**

```powershell
mvn -f backend\pom.xml test
```

Expected: all backend tests pass.

- [ ] **Step 3: Run migration check**

```powershell
mvn -f backend\pom.xml '-Dtest=FactControllerTests' '-Dspring.flyway.enabled=true' test
```

Expected: V1 through V8 apply successfully in H2 MySQL mode.

- [ ] **Step 4: Run diff checks**

```powershell
rg -n ('TO' + 'DO|T' + 'BD|FIX' + 'ME') backend docs/superpowers/plans/2026-06-13-backend-fact-service.md
git diff --check
```

Expected: no unfinished markers in edited files and no whitespace errors.

- [ ] **Step 5: Commit and push**

```powershell
git add backend docs/superpowers/plans/2026-06-13-backend-fact-service.md
git commit -m "feat: add backend fact service"
git push origin main
```
