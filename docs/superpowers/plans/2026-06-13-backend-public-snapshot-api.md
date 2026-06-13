# Backend Public Snapshot API Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Add the first public read layer so visitors can read only current published snapshots from `/api/public/**`.

**Architecture:** Build a small `publicapi` package that depends on the existing publication snapshot persistence. It exposes generic current snapshot list/detail endpoints backed only by `publication_snapshots.is_current = TRUE`; admin facts, pending review data, publication records, and approval records remain unavailable from public endpoints.

**Tech Stack:** Java 21, Spring Boot MVC, native MyBatis XML mapper extension, H2 test schema, JUnit 5, MockMvc.

---

### Task 1: RED Tests

**Files:**
- Create: `backend/src/test/java/com/worldcup/dataplatform/publicapi/PublicSnapshotControllerTests.java`
- Create: `backend/src/test/java/com/worldcup/dataplatform/publicapi/PublicSnapshotServiceTests.java`

- [ ] **Step 1: Write controller tests first**

Cover unauthenticated access to `GET /api/public/snapshots/{entityType}/{entityId}`, list current snapshots with `GET /api/public/snapshots`, and not-found response for unpublished entities.

- [ ] **Step 2: Write service tests first**

Cover current detail lookup, current page filtering by `entityType`, ensuring replaced historical snapshots are not returned, and missing current snapshot.

- [ ] **Step 3: Run RED**

```powershell
$env:JAVA_HOME='D:\Java\JDK21'
$env:Path="$env:JAVA_HOME\bin;$env:Path"
mvn -f backend\pom.xml '-Dtest=PublicSnapshotServiceTests' test
```

Expected: compile failure because `publicapi` service and DTO classes do not exist yet.

### Task 2: Mapper Extension And DTOs

**Files:**
- Modify: `backend/src/main/java/com/worldcup/dataplatform/publication/mapper/PublicationSnapshotMapper.java`
- Modify: `backend/src/main/resources/mapper/publication/PublicationSnapshotMapper.xml`
- Create: `backend/src/main/java/com/worldcup/dataplatform/publicapi/dto/PublicSnapshotQuery.java`
- Create: `backend/src/main/java/com/worldcup/dataplatform/publicapi/dto/PublicSnapshotResponse.java`

- [ ] **Step 1: Add mapper methods**

Add `countCurrentByQuery` and `selectCurrentPage` for current snapshots only.

- [ ] **Step 2: Add public DTOs**

Expose batch ID, entity type, entity ID, parsed snapshot JSON, snapshot hash, source version, and timestamps. Do not expose source fact ID or approval/publication record IDs.

### Task 3: Public Service And Controller

**Files:**
- Create: `backend/src/main/java/com/worldcup/dataplatform/publicapi/service/PublicSnapshotService.java`
- Create: `backend/src/main/java/com/worldcup/dataplatform/publicapi/controller/PublicSnapshotController.java`

- [ ] **Step 1: Implement service**

Read from `PublicationSnapshotMapper`, parse snapshot JSON through `ObjectMapper`, normalize page/pageSize to the existing 1/20/100 pattern, and return `ErrorCode.NOT_FOUND` when a current snapshot is missing.

- [ ] **Step 2: Implement controller**

Expose:

```text
GET /api/public/snapshots
GET /api/public/snapshots/{entityType}/{entityId}
```

### Task 4: Verification And Commit

**Files:**
- All files above

- [ ] **Step 1: Run focused tests**

```powershell
$env:JAVA_HOME='D:\Java\JDK21'
$env:Path="$env:JAVA_HOME\bin;$env:Path"
mvn -f backend\pom.xml '-Dtest=PublicSnapshotServiceTests,PublicSnapshotControllerTests' test
```

- [ ] **Step 2: Run full backend test suite**

```powershell
mvn -f backend\pom.xml test
```

- [ ] **Step 3: Run static checks**

```powershell
rg -n "T(O)DO|T(B)D|F(I)XME" backend docs/superpowers/plans/2026-06-13-backend-public-snapshot-api.md
git diff --check
```

- [ ] **Step 4: Commit and push**

```powershell
git add backend docs/superpowers/plans/2026-06-13-backend-public-snapshot-api.md
git commit -m "feat: add public snapshot api"
git push origin main
```
