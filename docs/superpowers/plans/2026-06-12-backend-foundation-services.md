# Backend Foundation Services Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Build the first backend support slice: common API infrastructure, dictionary/status reads, and basic admin auth/user services.

**Architecture:** Keep the Spring Boot backend as a modular monolith. Add common infrastructure first, then implement dictionary reads, then implement admin user login and token-backed current-user access. Use native MyBatis interfaces plus XML mappers.

**Tech Stack:** Java 21, Spring Boot 3.3.5, native MyBatis Spring Boot starter 3.0.x, Flyway, MySQL, H2 for tests, JUnit 5, MockMvc.

---

## File Structure

- Modify: `backend/pom.xml` for MyBatis, Spring Security crypto, and H2 test dependencies.
- Modify: `backend/src/main/resources/application.yml` for MyBatis mapper XML locations.
- Create: `backend/src/main/resources/db/migration/V4__admin_auth_schema.sql` for admin users, user roles, role permissions, and access tokens.
- Create: `backend/src/main/java/com/worldcup/dataplatform/common/**` for response, errors, request IDs, pagination, and ID generation.
- Create: `backend/src/main/java/com/worldcup/dataplatform/dictionary/**` and `backend/src/main/resources/mapper/dictionary/DictionaryMapper.xml`.
- Create: `backend/src/main/java/com/worldcup/dataplatform/auth/**` and `backend/src/main/resources/mapper/auth/*.xml`.
- Create: `backend/src/test/resources/application-test.yml` and `backend/src/test/resources/sql/foundation-test-schema.sql`.
- Create: focused tests under `backend/src/test/java/com/worldcup/dataplatform/common`, `dictionary`, and `auth`.

---

### Task 1: Common Infrastructure

**Files:**
- Create: `backend/src/test/java/com/worldcup/dataplatform/common/CommonApiInfrastructureTests.java`
- Create: `backend/src/main/java/com/worldcup/dataplatform/common/api/ApiResponse.java`
- Create: `backend/src/main/java/com/worldcup/dataplatform/common/error/ErrorCode.java`
- Create: `backend/src/main/java/com/worldcup/dataplatform/common/error/BusinessException.java`
- Create: `backend/src/main/java/com/worldcup/dataplatform/common/error/GlobalExceptionHandler.java`
- Create: `backend/src/main/java/com/worldcup/dataplatform/common/web/RequestIdFilter.java`
- Create: `backend/src/main/java/com/worldcup/dataplatform/common/web/TraceIdHolder.java`
- Create: `backend/src/main/java/com/worldcup/dataplatform/common/pagination/PageResult.java`
- Create: `backend/src/main/java/com/worldcup/dataplatform/common/id/IdGenerator.java`

- [ ] **Step 1: Write failing tests**

Create tests that assert:

```java
assertThat(ApiResponse.ok(Map.of("status", "UP")).success()).isTrue();
assertThat(ApiResponse.fail(ErrorCode.BAD_REQUEST, "bad input").code()).isEqualTo("BAD_REQUEST");
assertThat(new BusinessException(ErrorCode.NOT_FOUND, "missing").errorCode()).isEqualTo(ErrorCode.NOT_FOUND);
```

- [ ] **Step 2: Run the test and verify RED**

Run:

```powershell
$env:JAVA_HOME='D:\Java\JDK21'
$env:Path="$env:JAVA_HOME\bin;$env:Path"
mvn -f backend\pom.xml -Dtest=CommonApiInfrastructureTests test
```

Expected: compilation fails because common classes do not exist.

- [ ] **Step 3: Implement minimal common classes**

Implement immutable response records, enum error codes, business exception, global exception handler, request ID filter, page result, and ID generator.

- [ ] **Step 4: Run the test and verify GREEN**

Run the same Maven command. Expected: tests pass.

---

### Task 2: Dictionary Status Service

**Files:**
- Modify: `backend/pom.xml`
- Modify: `backend/src/main/resources/application.yml`
- Create: `backend/src/test/resources/application-test.yml`
- Create: `backend/src/test/resources/sql/foundation-test-schema.sql`
- Create: `backend/src/test/java/com/worldcup/dataplatform/dictionary/DictionaryServiceTests.java`
- Create: `backend/src/test/java/com/worldcup/dataplatform/dictionary/DictionaryControllerTests.java`
- Create: `backend/src/main/java/com/worldcup/dataplatform/dictionary/model/DictionaryItem.java`
- Create: `backend/src/main/java/com/worldcup/dataplatform/dictionary/dto/DictionaryItemResponse.java`
- Create: `backend/src/main/java/com/worldcup/dataplatform/dictionary/mapper/DictionaryMapper.java`
- Create: `backend/src/main/java/com/worldcup/dataplatform/dictionary/service/DictionaryService.java`
- Create: `backend/src/main/java/com/worldcup/dataplatform/dictionary/controller/DictionaryController.java`
- Create: `backend/src/main/resources/mapper/dictionary/DictionaryMapper.xml`

- [ ] **Step 1: Write failing service and controller tests**

Assert `competition_status` returns enabled rows ordered by `sort_order`, disabled rows are excluded, blank `dictType` returns `BAD_REQUEST`, and `/api/public/dictionaries?dictType=competition_status` returns the unified response body.

- [ ] **Step 2: Run and verify RED**

Run:

```powershell
mvn -f backend\pom.xml -Dtest=DictionaryServiceTests,DictionaryControllerTests test
```

Expected: compilation fails because dictionary classes do not exist.

- [ ] **Step 3: Implement MyBatis dependency and dictionary code**

Add MyBatis starter 3.0.x, configure mapper XML locations, add the dictionary model, mapper XML, service, DTO, and controller.

- [ ] **Step 4: Run and verify GREEN**

Run the same Maven command. Expected: tests pass.

---

### Task 3: Admin Auth/User Service

**Files:**
- Create: `backend/src/main/resources/db/migration/V4__admin_auth_schema.sql`
- Create: `backend/src/test/java/com/worldcup/dataplatform/auth/AuthServiceTests.java`
- Create: `backend/src/test/java/com/worldcup/dataplatform/auth/AuthControllerTests.java`
- Create: `backend/src/main/java/com/worldcup/dataplatform/auth/model/*.java`
- Create: `backend/src/main/java/com/worldcup/dataplatform/auth/dto/*.java`
- Create: `backend/src/main/java/com/worldcup/dataplatform/auth/mapper/*.java`
- Create: `backend/src/main/java/com/worldcup/dataplatform/auth/service/*.java`
- Create: `backend/src/main/java/com/worldcup/dataplatform/auth/security/*.java`
- Create: `backend/src/main/java/com/worldcup/dataplatform/auth/controller/*.java`
- Create: `backend/src/main/resources/mapper/auth/*.xml`

- [ ] **Step 1: Write failing auth tests**

Assert login succeeds for an enabled user with a BCrypt password, login rejects a wrong password, disabled users cannot log in, `/api/admin/auth/me` requires a bearer token, and a valid token returns user roles and permissions.

- [ ] **Step 2: Run and verify RED**

Run:

```powershell
mvn -f backend\pom.xml -Dtest=AuthServiceTests,AuthControllerTests test
```

Expected: compilation fails because auth classes do not exist.

- [ ] **Step 3: Implement auth schema, mappers, service, filter, and controllers**

Use BCrypt for password verification, SHA-256 hash for stored tokens, database-backed token lookup, and request attributes for the current admin user.

- [ ] **Step 4: Run and verify GREEN**

Run the same Maven command. Expected: tests pass.

---

### Task 4: Full Backend Verification

**Files:**
- Modify only files created or listed above.

- [ ] **Step 1: Run full backend tests**

```powershell
$env:JAVA_HOME='D:\Java\JDK21'
$env:Path="$env:JAVA_HOME\bin;$env:Path"
mvn -f backend\pom.xml test
```

Expected: all tests pass.

- [ ] **Step 2: Review git diff**

```powershell
git status --short
git diff --stat
```

Expected: only backend foundation service files and the implementation plan changed.

- [ ] **Step 3: Commit**

```powershell
git add backend docs/superpowers/plans/2026-06-12-backend-foundation-services.md
git commit -m "feat: add backend foundation services"
```
