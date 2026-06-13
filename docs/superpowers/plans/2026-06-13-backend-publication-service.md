# Backend Publication Service Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Add the first backend publication service so approved facts can be published into immutable snapshots and historical batches can be restored by switching current snapshots.

**Architecture:** Follow the existing Spring Boot + native MyBatis pattern used by fact, approval, evidence, and review services. The publication service owns `publication_records` and `publication_snapshots`, validates referenced facts and approved approval records through existing services, writes audit events, and updates fact publish state through `FactService`.

**Tech Stack:** Java 21, Spring Boot, Spring MVC validation, native MyBatis XML mapper, Flyway permission migration, H2 test schema, JUnit 5, MockMvc.

---

### Task 1: RED Tests And Test Schema

**Files:**
- Modify: `backend/src/test/resources/sql/foundation-test-schema.sql`
- Create: `backend/src/test/java/com/worldcup/dataplatform/publication/PublicationServiceTests.java`
- Create: `backend/src/test/java/com/worldcup/dataplatform/publication/PublicationControllerTests.java`

- [ ] **Step 1: Add publication tables to test schema**

Add `publication_snapshots` and `publication_records` with the same core columns as production V1.

- [ ] **Step 2: Seed publication permissions**

Add `publication:read`, `publication:publish`, and `publication:rollback` permissions to the test schema.

- [ ] **Step 3: Write service tests first**

Cover publishing an approved fact, rejecting unapproved facts, requiring approved publication approval records, listing publication records, rollback current snapshot switching, missing rollback batch, and audit creation.

- [ ] **Step 4: Write controller tests first**

Cover bearer-token requirement and the authenticated publish, list, and rollback flow.

- [ ] **Step 5: Run RED**

```powershell
$env:JAVA_HOME='D:\Java\JDK21'
$env:Path="$env:JAVA_HOME\bin;$env:Path"
mvn -f backend\pom.xml '-Dtest=PublicationServiceTests' test
```

Expected: compile failure because the `publication` package classes do not exist yet.

### Task 2: Persistence And DTOs

**Files:**
- Create: `backend/src/main/resources/db/migration/V11__publication_read_permission.sql`
- Create: `backend/src/main/java/com/worldcup/dataplatform/publication/model/PublicationSnapshot.java`
- Create: `backend/src/main/java/com/worldcup/dataplatform/publication/model/PublicationRecord.java`
- Create: `backend/src/main/java/com/worldcup/dataplatform/publication/mapper/PublicationSnapshotMapper.java`
- Create: `backend/src/main/java/com/worldcup/dataplatform/publication/mapper/PublicationRecordMapper.java`
- Create: `backend/src/main/resources/mapper/publication/PublicationSnapshotMapper.xml`
- Create: `backend/src/main/resources/mapper/publication/PublicationRecordMapper.xml`
- Create DTO records under `backend/src/main/java/com/worldcup/dataplatform/publication/dto/`

- [ ] **Step 1: Add publication read permission migration**

Add `publication:read` with a new permission ID and grant it to `SUPER_ADMIN`; `publication:publish` and `publication:rollback` already exist in V2 and are granted by V4.

- [ ] **Step 2: Create model and DTO records**

DTOs: publish request, rollback request, mutation context, query, snapshot response, record response, publish response, and rollback response.

- [ ] **Step 3: Create native MyBatis mappers**

Implement inserts, current-snapshot switching, duplicate snapshot lookup by batch/entity, record lookup, and paged record query.

### Task 3: Service And Controller

**Files:**
- Create: `backend/src/main/java/com/worldcup/dataplatform/publication/service/PublicationService.java`
- Create: `backend/src/main/java/com/worldcup/dataplatform/publication/controller/PublicationController.java`

- [ ] **Step 1: Implement `PublicationService.publish`**

Validate the fact is `reviewState=APPROVED`, validate the approval record is `status=APPROVED`, `approvalType=PUBLICATION`, `targetType=fact`, and `targetId=<factId>`, create an immutable snapshot, mark it current for the entity, create a publication record, update fact `publishState=PUBLISHED`, and write `publication:publish` audit.

- [ ] **Step 2: Implement `PublicationService.rollback`**

Validate the rollback approval record is `status=APPROVED`, `approvalType=ROLLBACK`, `targetType=publication`, and `targetId=<publicationBatchId>`, require snapshots for the target batch, switch each target snapshot to current for its entity, and write `publication:rollback` audit.

- [ ] **Step 3: Implement admin controller**

Expose:

```text
GET /api/admin/publications
POST /api/admin/publications/{factId}/publish
POST /api/admin/publications/{publicationBatchId}/rollback
```

### Task 4: Verification And Commit

**Files:**
- All files above

- [ ] **Step 1: Run focused tests**

```powershell
$env:JAVA_HOME='D:\Java\JDK21'
$env:Path="$env:JAVA_HOME\bin;$env:Path"
mvn -f backend\pom.xml '-Dtest=PublicationServiceTests,PublicationControllerTests' test
```

- [ ] **Step 2: Run full backend test suite**

```powershell
mvn -f backend\pom.xml test
```

- [ ] **Step 3: Run Flyway migration check**

```powershell
mvn -f backend\pom.xml '-Dtest=PublicationControllerTests' '-Dspring.flyway.enabled=true' test
```

- [ ] **Step 4: Static checks**

```powershell
rg -n "T(O)DO|T(B)D|F(I)XME" backend docs/superpowers/plans/2026-06-13-backend-publication-service.md
git diff --check
```

- [ ] **Step 5: Commit and push**

```powershell
git add backend docs/superpowers/plans/2026-06-13-backend-publication-service.md
git commit -m "feat: add backend publication service"
git push origin main
```
