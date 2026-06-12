# Backend Source Service Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Add source management for evidence data sources so administrators can create, update, enable, disable, and query trusted external sources.

**Architecture:** Keep `source` as a modular monolith package backed by the existing `evidence_sources` table. Validate source types against the `source_type` dictionary, use native MyBatis XML queries, and record create/update/enable/disable actions through `AuditLogService`.

**Tech Stack:** Java 21, Spring Boot 3.3.5, native MyBatis, MySQL/Flyway baseline schema, H2 integration tests, MockMvc.

---

## File Structure

- Create: `backend/src/main/java/com/worldcup/dataplatform/source/model/EvidenceSource.java`
- Create: `backend/src/main/java/com/worldcup/dataplatform/source/dto/SourceCreateRequest.java`
- Create: `backend/src/main/java/com/worldcup/dataplatform/source/dto/SourceUpdateRequest.java`
- Create: `backend/src/main/java/com/worldcup/dataplatform/source/dto/SourceEnableRequest.java`
- Create: `backend/src/main/java/com/worldcup/dataplatform/source/dto/SourceMutationContext.java`
- Create: `backend/src/main/java/com/worldcup/dataplatform/source/dto/SourceQuery.java`
- Create: `backend/src/main/java/com/worldcup/dataplatform/source/dto/SourceResponse.java`
- Create: `backend/src/main/java/com/worldcup/dataplatform/source/mapper/EvidenceSourceMapper.java`
- Create: `backend/src/main/java/com/worldcup/dataplatform/source/service/SourceService.java`
- Create: `backend/src/main/java/com/worldcup/dataplatform/source/controller/SourceController.java`
- Create: `backend/src/main/resources/mapper/source/EvidenceSourceMapper.xml`
- Modify: `backend/src/main/java/com/worldcup/dataplatform/dictionary/mapper/DictionaryMapper.java`
- Modify: `backend/src/main/java/com/worldcup/dataplatform/dictionary/service/DictionaryService.java`
- Modify: `backend/src/main/resources/mapper/dictionary/DictionaryMapper.xml`
- Modify: `backend/src/test/resources/sql/foundation-test-schema.sql`
- Create: `backend/src/test/java/com/worldcup/dataplatform/source/SourceServiceTests.java`
- Create: `backend/src/test/java/com/worldcup/dataplatform/source/SourceControllerTests.java`

---

### Task 1: Source Service and Audit Recording

**Files:**
- Test: `backend/src/test/java/com/worldcup/dataplatform/source/SourceServiceTests.java`
- Create all `source/model`, `source/dto`, `source/mapper`, and `source/service` files.
- Modify dictionary mapper/service to expose `existsEnabled("source_type", key)`.
- Modify test schema to include `evidence_sources` and more `source_type` seed rows.

- [ ] **Step 1: Write the failing service test**

Expected behavior:

```java
SourceResponse created = sourceService.create(
    new SourceCreateRequest("FIFA", "OFFICIAL", "https://www.fifa.com", 5, true, "Official source"),
    new SourceMutationContext("admin", "req-1", "trace-1", "127.0.0.1", "JUnit")
);
assertThat(created.id()).isNotNull();
assertThat(sourceService.findById(created.id()).name()).isEqualTo("FIFA");
assertThat(auditLogService.findPage(new AuditLogQuery("admin", "source:create", "source", String.valueOf(created.id()), 1, 10)).total()).isEqualTo(1);
```

Also assert invalid `type` returns `BAD_REQUEST`, updating a missing source returns `NOT_FOUND`, and disabling a source records `source:disable`.

- [ ] **Step 2: Run test to verify RED**

```powershell
$env:JAVA_HOME='D:\Java\JDK21'
$env:Path="$env:JAVA_HOME\bin;$env:Path"
mvn -f backend\pom.xml -Dtest=SourceServiceTests test
```

Expected: compilation fails because source service classes do not exist.

- [ ] **Step 3: Write minimal implementation**

Implement validation, MyBatis CRUD, dictionary type checks, audit recording, and page query.

- [ ] **Step 4: Run test to verify GREEN**

Run the same Maven command. Expected: tests pass.

---

### Task 2: Admin Source Controller

**Files:**
- Test: `backend/src/test/java/com/worldcup/dataplatform/source/SourceControllerTests.java`
- Create: `backend/src/main/java/com/worldcup/dataplatform/source/controller/SourceController.java`

- [ ] **Step 1: Write the failing controller test**

Expected behavior:

```java
mockMvc.perform(post("/api/admin/sources")
        .header("Authorization", "Bearer " + token)
        .contentType(MediaType.APPLICATION_JSON)
        .content(sourceJson))
    .andExpect(status().isOk())
    .andExpect(jsonPath("$.data.name").value("FIFA"));
```

Also assert unauthenticated access returns `UNAUTHORIZED`, list filtering works, detail lookup works, and `PATCH /api/admin/sources/{sourceId}/enabled` disables the source.

- [ ] **Step 2: Run test to verify RED**

```powershell
mvn -f backend\pom.xml -Dtest=SourceControllerTests test
```

Expected: test fails because the controller does not exist.

- [ ] **Step 3: Write minimal implementation**

Expose:

- `GET /api/admin/sources`
- `GET /api/admin/sources/{sourceId}`
- `POST /api/admin/sources`
- `PUT /api/admin/sources/{sourceId}`
- `PATCH /api/admin/sources/{sourceId}/enabled`

- [ ] **Step 4: Run test to verify GREEN**

Run the same Maven command. Expected: tests pass.

---

### Task 3: Full Verification and Commit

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

Expected: no whitespace errors and only source service files, dictionary support, test schema, tests, and this plan changed.

- [ ] **Step 3: Commit and push**

```powershell
git add backend docs/superpowers/plans/2026-06-13-backend-source-service.md
git commit -m "feat: add backend source service"
git push origin main
```
