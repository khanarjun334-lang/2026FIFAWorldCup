# Backend Sync Service Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Add the sync job foundation so ingestion workflows can register idempotent jobs, report status, retry failed work, replay dead-letter jobs, and inspect job history.

**Architecture:** Keep `sync` as a modular monolith package backed by the existing `sync_jobs` table. The service owns validation and state transitions, uses native MyBatis XML, verifies optional source references against `evidence_sources`, and records mutating actions through `AuditLogService`. This iteration does not execute real collectors and does not implement internal request signatures.

**Tech Stack:** Java 21, Spring Boot 3.3.5, native MyBatis, MySQL/Flyway baseline schema, H2 integration tests, MockMvc.

---

## File Structure

- Create: `backend/src/main/java/com/worldcup/dataplatform/sync/model/SyncJob.java`
- Create: `backend/src/main/java/com/worldcup/dataplatform/sync/dto/SyncJobRunRequest.java`
- Create: `backend/src/main/java/com/worldcup/dataplatform/sync/dto/SyncJobReportRequest.java`
- Create: `backend/src/main/java/com/worldcup/dataplatform/sync/dto/SyncJobRetryRequest.java`
- Create: `backend/src/main/java/com/worldcup/dataplatform/sync/dto/SyncJobDeadLetterReplayRequest.java`
- Create: `backend/src/main/java/com/worldcup/dataplatform/sync/dto/SyncJobMutationContext.java`
- Create: `backend/src/main/java/com/worldcup/dataplatform/sync/dto/SyncJobQuery.java`
- Create: `backend/src/main/java/com/worldcup/dataplatform/sync/dto/SyncJobResponse.java`
- Create: `backend/src/main/java/com/worldcup/dataplatform/sync/mapper/SyncJobMapper.java`
- Create: `backend/src/main/java/com/worldcup/dataplatform/sync/service/SyncJobService.java`
- Create: `backend/src/main/java/com/worldcup/dataplatform/sync/controller/InternalSyncJobController.java`
- Create: `backend/src/main/java/com/worldcup/dataplatform/sync/controller/AdminSyncJobController.java`
- Create: `backend/src/main/resources/mapper/sync/SyncJobMapper.xml`
- Create: `backend/src/main/resources/db/migration/V5__source_sync_permissions.sql`
- Modify: `backend/src/test/resources/sql/foundation-test-schema.sql`
- Create: `backend/src/test/java/com/worldcup/dataplatform/sync/SyncJobServiceTests.java`
- Create: `backend/src/test/java/com/worldcup/dataplatform/sync/SyncJobControllerTests.java`

---

### Task 1: Sync Job Service and Mapper

**Files:**
- Test: `backend/src/test/java/com/worldcup/dataplatform/sync/SyncJobServiceTests.java`
- Create all `sync/model`, `sync/dto`, `sync/mapper`, and `sync/service` files.
- Modify test schema to include `sync_jobs`.
- Add a Flyway seed migration for `source:read`, `source:write`, `sync:read`, and `sync:write` permissions.

- [ ] **Step 1: Write the failing service test**

Expected behavior:

```java
SyncJobResponse created = syncJobService.run(
        "player-current-club",
        new SyncJobRunRequest("SYNC-20260613-001", "idem-player-100", sourceId, "hash-1", null, null),
        context
);
assertThat(created.status()).isEqualTo("PENDING");
assertThat(syncJobService.run("player-current-club", duplicateRequest, context).id()).isEqualTo(created.id());
assertThat(auditLogService.findPage(new AuditLogQuery("internal", "sync:run", "sync_job", String.valueOf(created.id()), 1, 10)).total()).isEqualTo(1);
```

Also assert reporting `SUCCESS`, reporting a non-retryable failure into `DEAD_LETTER`, retrying creates a new pending job, replaying a dead-letter job creates a new pending job, and missing source references return `NOT_FOUND`.

- [ ] **Step 2: Run test to verify RED**

```powershell
$env:JAVA_HOME='D:\Java\JDK21'
$env:Path="$env:JAVA_HOME\bin;$env:Path"
mvn -f backend\pom.xml -Dtest=SyncJobServiceTests test
```

Expected: compilation fails because sync service classes do not exist.

- [ ] **Step 3: Write minimal implementation**

Implement validation, idempotent run creation, status report transitions, retry creation, dead-letter replay creation, MyBatis queries, and audit recording.

- [ ] **Step 4: Run test to verify GREEN**

Run the same Maven command. Expected: tests pass.

---

### Task 2: Internal Sync Job Controller

**Files:**
- Test: `backend/src/test/java/com/worldcup/dataplatform/sync/SyncJobControllerTests.java`
- Create: `backend/src/main/java/com/worldcup/dataplatform/sync/controller/InternalSyncJobController.java`

- [ ] **Step 1: Write the failing controller test**

Expected behavior:

```java
mockMvc.perform(post("/api/internal/sync-jobs/{jobCode}/run", "player-current-club")
        .header("X-Actor", "collector")
        .contentType(MediaType.APPLICATION_JSON)
        .content(runJson))
    .andExpect(status().isOk())
    .andExpect(jsonPath("$.data.status").value("PENDING"));
```

Also assert `/report`, `/retry`, and `/dead-letter/replay` return the expected status and job IDs.

- [ ] **Step 2: Run test to verify RED**

```powershell
mvn -f backend\pom.xml -Dtest=SyncJobControllerTests test
```

Expected: controller endpoints return 404 before implementation.

- [ ] **Step 3: Write minimal implementation**

Expose:

- `POST /api/internal/sync-jobs/{jobCode}/run`
- `POST /api/internal/sync-jobs/{jobId}/report`
- `POST /api/internal/sync-jobs/{jobId}/retry`
- `POST /api/internal/sync-jobs/{jobId}/dead-letter/replay`

- [ ] **Step 4: Run test to verify GREEN**

Run the same Maven command. Expected: tests pass.

---

### Task 3: Admin Sync Job Query Controller

**Files:**
- Test: `backend/src/test/java/com/worldcup/dataplatform/sync/SyncJobControllerTests.java`
- Create: `backend/src/main/java/com/worldcup/dataplatform/sync/controller/AdminSyncJobController.java`

- [ ] **Step 1: Extend the controller test**

Expected behavior:

```java
mockMvc.perform(get("/api/admin/sync-jobs")
        .header("Authorization", "Bearer " + token)
        .param("status", "PENDING"))
    .andExpect(status().isOk())
    .andExpect(jsonPath("$.data.total").value(1));
```

Also assert unauthenticated admin access returns `UNAUTHORIZED` and `GET /api/admin/sync-jobs/{jobId}` returns detail.

- [ ] **Step 2: Run test to verify RED**

```powershell
mvn -f backend\pom.xml -Dtest=SyncJobControllerTests test
```

Expected: admin sync endpoints return 404 before implementation.

- [ ] **Step 3: Write minimal implementation**

Expose:

- `GET /api/admin/sync-jobs`
- `GET /api/admin/sync-jobs/{jobId}`

- [ ] **Step 4: Run test to verify GREEN**

Run the same Maven command. Expected: tests pass.

---

### Task 4: Full Verification and Commit

**Files:**
- All files listed above.

- [ ] **Step 1: Run full backend tests**

```powershell
$env:JAVA_HOME='D:\Java\JDK21'
$env:Path="$env:JAVA_HOME\bin;$env:Path"
mvn -f backend\pom.xml test
```

Expected: all tests pass.

- [ ] **Step 2: Check diff**

```powershell
git diff --check
git status --short
```

Expected: no whitespace errors and only sync service files, test schema, tests, and this plan changed.

- [ ] **Step 3: Commit and push**

```powershell
git add backend docs/superpowers/plans/2026-06-13-backend-sync-service.md
git commit -m "feat: add backend sync service"
git push origin main
```
