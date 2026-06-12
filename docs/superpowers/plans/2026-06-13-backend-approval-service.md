# Backend Approval Service Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Add the approval foundation so publishing, rollback, rule changes, and other guarded actions can create, inspect, approve, and reject auditable approval records.

**Architecture:** Keep `approval` as a modular monolith package backed by the existing `approvals` table. The service owns validation and state transitions, uses native MyBatis XML, and records create/approve/reject actions through `AuditLogService`. This iteration does not execute publication or rollback side effects; later business services will reference approved approval IDs.

**Tech Stack:** Java 21, Spring Boot 3.3.5, native MyBatis, MySQL/Flyway baseline schema, H2 integration tests, MockMvc.

---

## File Structure

- Create: `backend/src/main/java/com/worldcup/dataplatform/approval/model/Approval.java`
- Create: `backend/src/main/java/com/worldcup/dataplatform/approval/dto/ApprovalCreateRequest.java`
- Create: `backend/src/main/java/com/worldcup/dataplatform/approval/dto/ApprovalDecisionRequest.java`
- Create: `backend/src/main/java/com/worldcup/dataplatform/approval/dto/ApprovalMutationContext.java`
- Create: `backend/src/main/java/com/worldcup/dataplatform/approval/dto/ApprovalQuery.java`
- Create: `backend/src/main/java/com/worldcup/dataplatform/approval/dto/ApprovalResponse.java`
- Create: `backend/src/main/java/com/worldcup/dataplatform/approval/mapper/ApprovalMapper.java`
- Create: `backend/src/main/java/com/worldcup/dataplatform/approval/service/ApprovalService.java`
- Create: `backend/src/main/java/com/worldcup/dataplatform/approval/controller/ApprovalController.java`
- Create: `backend/src/main/resources/mapper/approval/ApprovalMapper.xml`
- Create: `backend/src/main/resources/db/migration/V6__approval_permissions.sql`
- Modify: `backend/src/test/resources/sql/foundation-test-schema.sql`
- Create: `backend/src/test/java/com/worldcup/dataplatform/approval/ApprovalServiceTests.java`
- Create: `backend/src/test/java/com/worldcup/dataplatform/approval/ApprovalControllerTests.java`

---

### Task 1: Approval Service and Mapper

**Files:**
- Test: `backend/src/test/java/com/worldcup/dataplatform/approval/ApprovalServiceTests.java`
- Create all `approval/model`, `approval/dto`, `approval/mapper`, and `approval/service` files.
- Modify test schema to include `approvals`.
- Add Flyway seed migration for `approval:read` and `approval:write`.

- [ ] **Step 1: Write the failing service test**

Expected behavior:

```java
ApprovalResponse created = approvalService.create(
        new ApprovalCreateRequest("PUBLICATION", "fact", "100", "Publish verified fact"),
        context
);
assertThat(created.status()).isEqualTo("PENDING");
assertThat(approvalService.approve(created.id(), new ApprovalDecisionRequest("Evidence verified"), context).status()).isEqualTo("APPROVED");
assertThat(auditLogService.findPage(new AuditLogQuery("admin", "approval:approve", "approval", String.valueOf(created.id()), 1, 10)).total()).isEqualTo(1);
```

Also assert rejecting records `REJECTED`, already-resolved approvals cannot be approved again, missing approvals return `NOT_FOUND`, and listing by status/target returns expected rows.

- [ ] **Step 2: Run test to verify RED**

```powershell
$env:JAVA_HOME='D:\Java\JDK21'
$env:Path="$env:JAVA_HOME\bin;$env:Path"
mvn -f backend\pom.xml -Dtest=ApprovalServiceTests test
```

Expected: compilation fails because approval service classes do not exist.

- [ ] **Step 3: Write minimal implementation**

Implement validation, MyBatis CRUD, pending-only approve/reject transitions, resolved timestamps, page queries, and audit recording.

- [ ] **Step 4: Run test to verify GREEN**

Run the same Maven command. Expected: tests pass.

---

### Task 2: Admin Approval Controller

**Files:**
- Test: `backend/src/test/java/com/worldcup/dataplatform/approval/ApprovalControllerTests.java`
- Create: `backend/src/main/java/com/worldcup/dataplatform/approval/controller/ApprovalController.java`

- [ ] **Step 1: Write the failing controller test**

Expected behavior:

```java
mockMvc.perform(post("/api/admin/approvals")
        .header("Authorization", "Bearer " + token)
        .contentType(MediaType.APPLICATION_JSON)
        .content(approvalJson))
    .andExpect(status().isOk())
    .andExpect(jsonPath("$.data.status").value("PENDING"));
```

Also assert unauthenticated access returns `UNAUTHORIZED`, `GET /api/admin/approvals` filters by status, `GET /api/admin/approvals/{approvalId}` returns detail, `POST /approve` resolves to `APPROVED`, and `POST /reject` resolves to `REJECTED`.

- [ ] **Step 2: Run test to verify RED**

```powershell
mvn -f backend\pom.xml -Dtest=ApprovalControllerTests test
```

Expected: controller endpoints return 404 before implementation.

- [ ] **Step 3: Write minimal implementation**

Expose:

- `GET /api/admin/approvals`
- `GET /api/admin/approvals/{approvalId}`
- `POST /api/admin/approvals`
- `POST /api/admin/approvals/{approvalId}/approve`
- `POST /api/admin/approvals/{approvalId}/reject`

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

Expected: no whitespace errors and only approval service files, approval permission migration, test schema, tests, and this plan changed.

- [ ] **Step 3: Commit and push**

```powershell
git add backend docs/superpowers/plans/2026-06-13-backend-approval-service.md
git commit -m "feat: add backend approval service"
git push origin main
```
