# Backend Audit Service Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Add the backend audit service so future admin write actions can record audit logs and administrators can query audit records.

**Architecture:** Keep `audit` as a modular monolith package. Provide an internal `AuditLogService.record(...)` API for other modules and a protected admin read endpoint backed by native MyBatis XML queries. Use the existing `audit_logs` table from `V1__baseline_schema.sql`.

**Tech Stack:** Java 21, Spring Boot 3.3.5, native MyBatis, MySQL/Flyway schema, H2 integration tests, MockMvc.

---

## File Structure

- Create: `backend/src/main/java/com/worldcup/dataplatform/audit/model/AuditLog.java`
- Create: `backend/src/main/java/com/worldcup/dataplatform/audit/dto/AuditLogRecordCommand.java`
- Create: `backend/src/main/java/com/worldcup/dataplatform/audit/dto/AuditLogQuery.java`
- Create: `backend/src/main/java/com/worldcup/dataplatform/audit/dto/AuditLogResponse.java`
- Create: `backend/src/main/java/com/worldcup/dataplatform/audit/mapper/AuditLogMapper.java`
- Create: `backend/src/main/java/com/worldcup/dataplatform/audit/service/AuditLogService.java`
- Create: `backend/src/main/java/com/worldcup/dataplatform/audit/controller/AuditLogController.java`
- Create: `backend/src/main/resources/mapper/audit/AuditLogMapper.xml`
- Modify: `backend/src/test/resources/sql/foundation-test-schema.sql`
- Create: `backend/src/test/java/com/worldcup/dataplatform/audit/AuditLogServiceTests.java`
- Create: `backend/src/test/java/com/worldcup/dataplatform/audit/AuditLogControllerTests.java`

---

### Task 1: Audit Log Recording

**Files:**
- Test: `backend/src/test/java/com/worldcup/dataplatform/audit/AuditLogServiceTests.java`
- Create: `backend/src/main/java/com/worldcup/dataplatform/audit/dto/AuditLogRecordCommand.java`
- Create: `backend/src/main/java/com/worldcup/dataplatform/audit/model/AuditLog.java`
- Create: `backend/src/main/java/com/worldcup/dataplatform/audit/mapper/AuditLogMapper.java`
- Create: `backend/src/main/java/com/worldcup/dataplatform/audit/service/AuditLogService.java`
- Create: `backend/src/main/resources/mapper/audit/AuditLogMapper.xml`
- Modify: `backend/src/test/resources/sql/foundation-test-schema.sql`

- [ ] **Step 1: Write the failing test**

Expected behavior:

```java
AuditLogRecordCommand command = new AuditLogRecordCommand(
        "admin",
        "competition:create",
        "competition",
        "1",
        "req-1",
        "trace-1",
        "127.0.0.1",
        "JUnit",
        "{\"before\":null}",
        "{\"after\":{\"name\":\"World Cup\"}}",
        "SUCCESS"
);
auditLogService.record(command);
assertThat(auditLogService.findPage(new AuditLogQuery(null, null, null, null, 1, 10)).list()).hasSize(1);
```

- [ ] **Step 2: Run test to verify RED**

```powershell
$env:JAVA_HOME='D:\Java\JDK21'
$env:Path="$env:JAVA_HOME\bin;$env:Path"
mvn -f backend\pom.xml -Dtest=AuditLogServiceTests test
```

Expected: compilation fails because audit service classes do not exist.

- [ ] **Step 3: Write minimal implementation**

Implement `AuditLogMapper.insert`, `AuditLogMapper.countByQuery`, `AuditLogMapper.selectPage`, and `AuditLogService.record/findPage`.

- [ ] **Step 4: Run test to verify GREEN**

Run the same Maven command. Expected: tests pass.

---

### Task 2: Admin Audit Log Query Endpoint

**Files:**
- Test: `backend/src/test/java/com/worldcup/dataplatform/audit/AuditLogControllerTests.java`
- Create: `backend/src/main/java/com/worldcup/dataplatform/audit/controller/AuditLogController.java`
- Use existing: `backend/src/main/java/com/worldcup/dataplatform/auth/security/AdminAuthenticationFilter.java`

- [ ] **Step 1: Write the failing controller test**

Expected behavior:

```java
mockMvc.perform(get("/api/admin/audit-logs")
        .header("Authorization", "Bearer " + token)
        .param("actor", "admin")
        .param("page", "1")
        .param("pageSize", "10"))
    .andExpect(status().isOk())
    .andExpect(jsonPath("$.data.total").value(1));
```

- [ ] **Step 2: Run test to verify RED**

```powershell
mvn -f backend\pom.xml -Dtest=AuditLogControllerTests test
```

Expected: test fails because the controller does not exist.

- [ ] **Step 3: Write minimal implementation**

Expose `GET /api/admin/audit-logs` with filters `actor`, `action`, `targetType`, `targetId`, `page`, and `pageSize`. Return `ApiResponse<PageResult<AuditLogResponse>>`.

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

Expected: no whitespace errors and only audit service files plus this plan changed.

- [ ] **Step 3: Commit and push**

```powershell
git add backend docs/superpowers/plans/2026-06-13-backend-audit-service.md
git commit -m "feat: add backend audit service"
git push origin main
```
