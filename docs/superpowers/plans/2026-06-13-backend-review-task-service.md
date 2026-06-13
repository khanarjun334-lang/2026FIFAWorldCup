# Backend Review Task Service Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Add the first backend review task service so pending facts can enter a review queue and reviewers can approve, reject, or request more evidence.

**Architecture:** Follow the existing Spring Boot + native MyBatis service pattern used by fact, evidence, source, and approval services. The review service persists queue records in the existing `review_tasks` table, validates referenced facts through `FactService`, updates fact review state for approve/reject decisions, and records audit events for creation and decisions.

**Tech Stack:** Java 21, Spring Boot, Spring MVC validation, native MyBatis XML mapper, Flyway permission migration, H2 test schema, JUnit 5, MockMvc.

---

### Task 1: RED Tests And Test Schema

**Files:**
- Modify: `backend/src/test/resources/sql/foundation-test-schema.sql`
- Create: `backend/src/test/java/com/worldcup/dataplatform/review/ReviewTaskServiceTests.java`
- Create: `backend/src/test/java/com/worldcup/dataplatform/review/ReviewTaskControllerTests.java`

- [ ] **Step 1: Add `review_tasks` to test schema**

Add columns from production V1: `fact_id`, `assigned_to`, `status`, `decision`, `decision_note`, `created_at`, `updated_at`, and `resolved_at`.

- [ ] **Step 2: Seed review permissions**

Add `review:read` and `review:write` permissions to the test schema.

- [ ] **Step 3: Write service tests first**

Cover task creation for a fact, filtered queue query, approve, reject, request evidence, already-resolved conflict, missing task lookup, and audit creation.

- [ ] **Step 4: Write controller tests first**

Cover bearer-token requirement and the authenticated create, list, detail, approve/reject/request-evidence flow.

- [ ] **Step 5: Run RED**

```powershell
$env:JAVA_HOME='D:\Java\JDK21'
$env:Path="$env:JAVA_HOME\bin;$env:Path"
mvn -f backend\pom.xml '-Dtest=ReviewTaskServiceTests' test
```

Expected: compile failure because the `review` package classes do not exist yet.

### Task 2: Persistence And DTOs

**Files:**
- Create: `backend/src/main/resources/db/migration/V10__review_task_permissions.sql`
- Create: `backend/src/main/java/com/worldcup/dataplatform/review/model/ReviewTask.java`
- Create: `backend/src/main/java/com/worldcup/dataplatform/review/mapper/ReviewTaskMapper.java`
- Create: `backend/src/main/resources/mapper/review/ReviewTaskMapper.xml`
- Create: `backend/src/main/java/com/worldcup/dataplatform/review/dto/ReviewTaskCreateRequest.java`
- Create: `backend/src/main/java/com/worldcup/dataplatform/review/dto/ReviewTaskDecisionRequest.java`
- Create: `backend/src/main/java/com/worldcup/dataplatform/review/dto/ReviewTaskMutationContext.java`
- Create: `backend/src/main/java/com/worldcup/dataplatform/review/dto/ReviewTaskQuery.java`
- Create: `backend/src/main/java/com/worldcup/dataplatform/review/dto/ReviewTaskResponse.java`

- [ ] **Step 1: Add review permissions migration**

Add `review:read` and `review:write` with new permission IDs and grant them to `SUPER_ADMIN`.

- [ ] **Step 2: Create model and DTO records**

Use status constants `PENDING`, `APPROVED`, `REJECTED`, and `NEEDS_EVIDENCE`; decisions are `APPROVE`, `REJECT`, and `REQUEST_EVIDENCE`.

- [ ] **Step 3: Create native MyBatis mapper**

Implement `insert`, `update`, `selectById`, `countByQuery`, and `selectPage` with optional filters for fact, assigned reviewer, status, and decision.

### Task 3: Service And Controller

**Files:**
- Create: `backend/src/main/java/com/worldcup/dataplatform/review/service/ReviewTaskService.java`
- Create: `backend/src/main/java/com/worldcup/dataplatform/review/controller/ReviewTaskController.java`

- [ ] **Step 1: Implement `ReviewTaskService`**

Validate referenced facts, create pending tasks, reject decisions against non-pending tasks with `ErrorCode.CONFLICT`, update fact state to `APPROVED` or `REJECTED` for approve/reject, keep fact state pending for request-evidence, and write audit actions `review:create`, `review:approve`, `review:reject`, and `review:request-evidence`.

- [ ] **Step 2: Implement admin controller**

Expose:

```text
GET /api/admin/review-tasks
GET /api/admin/review-tasks/{taskId}
POST /api/admin/review-tasks
POST /api/admin/review-tasks/{taskId}/approve
POST /api/admin/review-tasks/{taskId}/reject
POST /api/admin/review-tasks/{taskId}/request-evidence
```

Build mutation context from `AdminUserContext`, request IP, user agent, and `TraceIdHolder`.

### Task 4: Verification And Commit

**Files:**
- Verify all files above.

- [ ] **Step 1: Run focused tests**

```powershell
mvn -f backend\pom.xml '-Dtest=ReviewTaskServiceTests,ReviewTaskControllerTests' test
```

Expected: all review task tests pass.

- [ ] **Step 2: Run backend regression suite**

```powershell
mvn -f backend\pom.xml test
```

Expected: all backend tests pass.

- [ ] **Step 3: Run migration check**

```powershell
mvn -f backend\pom.xml '-Dtest=ReviewTaskControllerTests' '-Dspring.flyway.enabled=true' test
```

Expected: V1 through V10 apply successfully in H2 MySQL mode.

- [ ] **Step 4: Run diff checks**

```powershell
rg -n ('TO' + 'DO|T' + 'BD|FIX' + 'ME') backend docs/superpowers/plans/2026-06-13-backend-review-task-service.md
git diff --check
```

Expected: no unfinished markers in edited files and no whitespace errors.

- [ ] **Step 5: Commit and push**

```powershell
git add backend docs/superpowers/plans/2026-06-13-backend-review-task-service.md
git commit -m "feat: add backend review task service"
git push origin main
```
