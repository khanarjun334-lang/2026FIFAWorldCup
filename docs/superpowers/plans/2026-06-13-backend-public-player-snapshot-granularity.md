# Backend Public Player Snapshot Granularity Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Fix publication snapshot current-state granularity so one entity can expose multiple current facts, enabling future public player detail aggregation such as `/api/public/players/{playerId}`.

**Architecture:** Keep the existing immutable `publication_snapshots` table shape. Treat `snapshot_json.factKey` as the fact-level discriminator in application code, so current switching clears only snapshots for the same `(entityType, entityId, factKey)` instead of clearing every current snapshot for the entity.

**Tech Stack:** Java 21, Spring Boot, native MyBatis XML mapper, H2 test schema, JUnit 5, MockMvc.

**Out of scope:** The existing production unique key remains `(publication_batch_id, entity_type, entity_id)`, so publishing multiple facts for the same entity inside one batch still requires a later migration that promotes `fact_key` to a first-class column.

---

### Task 1: RED Tests

**Files:**
- Modify: `backend/src/test/java/com/worldcup/dataplatform/publication/PublicationServiceTests.java`
- Modify: `backend/src/test/java/com/worldcup/dataplatform/publicapi/PublicSnapshotServiceTests.java`
- Modify: `backend/src/test/java/com/worldcup/dataplatform/publicapi/PublicSnapshotControllerTests.java`

- [ ] **Step 1: Prove different fact keys can coexist**

Publish `name` and `current_club` facts for the same `PLAYER/100`; expect both snapshots to remain current.

- [ ] **Step 2: Prove replacement is scoped to one fact key**

Publish `name`, publish `current_club`, then publish a newer `name`; expect only the older `name` snapshot to become non-current and `current_club` to stay current.

- [ ] **Step 3: Prove public API can return all current facts for an entity**

Expose and test an entity-facts endpoint returning all current snapshots for `PLAYER/100`.

- [ ] **Step 4: Run RED**

```powershell
$env:JAVA_HOME='D:\Java\JDK21'
$env:Path="$env:JAVA_HOME\bin;$env:Path"
mvn -f backend\pom.xml '-Dtest=PublicationServiceTests,PublicSnapshotServiceTests,PublicSnapshotControllerTests' test
```

Expected: assertions fail because the current implementation clears all current snapshots for an entity.

### Task 2: Mapper Extensions

**Files:**
- Modify: `backend/src/main/java/com/worldcup/dataplatform/publication/mapper/PublicationSnapshotMapper.java`
- Modify: `backend/src/main/resources/mapper/publication/PublicationSnapshotMapper.xml`

- [ ] **Step 1: Add current list lookup by entity**

Add `selectCurrentListByEntity(entityType, entityId)` so services can inspect current snapshots and compare parsed `factKey`.

- [ ] **Step 2: Add targeted current clear by snapshot ID**

Add `clearCurrentById(id, updatedAt)` to avoid entity-wide current clearing.

### Task 3: Publication Service Granularity

**Files:**
- Modify: `backend/src/main/java/com/worldcup/dataplatform/publication/service/PublicationService.java`

- [ ] **Step 1: Scope publish switching by fact key**

Before inserting a current snapshot, parse current snapshots for the same entity and clear only those whose `snapshot_json.factKey` matches the fact being published.

- [ ] **Step 2: Scope rollback switching by fact key**

When restoring snapshots from a batch, clear only current snapshots with the same entity and fact key as each restored snapshot, then mark the restored snapshot current.

### Task 4: Public Entity Facts API

**Files:**
- Modify: `backend/src/main/java/com/worldcup/dataplatform/publicapi/service/PublicSnapshotService.java`
- Modify: `backend/src/main/java/com/worldcup/dataplatform/publicapi/controller/PublicSnapshotController.java`

- [ ] **Step 1: Add service list method**

Add `findCurrentByEntity(entityType, entityId)` returning all current fact snapshots for the entity.

- [ ] **Step 2: Add controller endpoint**

Expose:

```text
GET /api/public/snapshots/{entityType}/{entityId}/facts
```

### Task 5: Verification And Commit

**Files:**
- All files above

- [ ] **Step 1: Run focused tests**

```powershell
$env:JAVA_HOME='D:\Java\JDK21'
$env:Path="$env:JAVA_HOME\bin;$env:Path"
mvn -f backend\pom.xml '-Dtest=PublicationServiceTests,PublicSnapshotServiceTests,PublicSnapshotControllerTests' test
```

- [ ] **Step 2: Run full backend test suite**

```powershell
mvn -f backend\pom.xml test
```

- [ ] **Step 3: Static checks**

```powershell
rg -n "T(O)DO|T(B)D|F(I)XME" backend docs/superpowers/plans/2026-06-13-backend-public-player-snapshot-granularity.md
git diff --check
```

- [ ] **Step 4: Commit and push**

```powershell
git add backend docs/superpowers/plans/2026-06-13-backend-public-player-snapshot-granularity.md
git commit -m "fix: scope current publication snapshots by fact"
git push origin main
```
