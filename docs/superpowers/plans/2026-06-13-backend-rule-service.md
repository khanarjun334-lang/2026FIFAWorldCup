# Backend Rule Service Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Add a backend rule configuration service for storing and managing versioned JSON rules used later by conflict checks, evidence scoring, and publish admission.

**Architecture:** Follow the existing Spring Boot + native MyBatis service pattern used by source, sync, and approval services. The first slice only manages rule metadata and JSON configuration, records audit logs, and exposes authenticated admin endpoints; it does not execute or interpret rules.

**Tech Stack:** Java 21, Spring Boot, Spring MVC validation, native MyBatis XML mapper, Flyway, H2 test schema, JUnit 5, MockMvc.

---

### Task 1: RED Tests And Test Schema

**Files:**
- Modify: `backend/src/test/resources/sql/foundation-test-schema.sql`
- Create: `backend/src/test/java/com/worldcup/dataplatform/rule/RuleServiceTests.java`
- Create: `backend/src/test/java/com/worldcup/dataplatform/rule/RuleControllerTests.java`

- [ ] **Step 1: Add `system_rules` to test schema**

Add a table with `rule_code`, `rule_name`, `rule_type`, `rule_config`, `version`, `enabled`, timestamps, plus `rule:read` and `rule:write` permissions.

- [ ] **Step 2: Write service tests first**

Cover create, duplicate rule code conflict, update version bump, enable/disable version bump, filtered page query, missing rule not found, and audit log creation.

- [ ] **Step 3: Write controller tests first**

Cover bearer-token requirement and the authenticated create, detail, list, update, disable flow.

- [ ] **Step 4: Run RED**

Run:

```powershell
$env:JAVA_HOME='D:\Java\JDK21'
$env:Path="$env:JAVA_HOME\bin;$env:Path"
mvn -f backend\pom.xml '-Dtest=RuleServiceTests' test
```

Expected: compile failure because the `rule` package classes do not exist yet.

### Task 2: Persistence And DTOs

**Files:**
- Create: `backend/src/main/resources/db/migration/V7__system_rules.sql`
- Create: `backend/src/main/java/com/worldcup/dataplatform/rule/model/SystemRule.java`
- Create: `backend/src/main/java/com/worldcup/dataplatform/rule/mapper/SystemRuleMapper.java`
- Create: `backend/src/main/resources/mapper/rule/SystemRuleMapper.xml`
- Create: `backend/src/main/java/com/worldcup/dataplatform/rule/dto/RuleCreateRequest.java`
- Create: `backend/src/main/java/com/worldcup/dataplatform/rule/dto/RuleUpdateRequest.java`
- Create: `backend/src/main/java/com/worldcup/dataplatform/rule/dto/RuleEnableRequest.java`
- Create: `backend/src/main/java/com/worldcup/dataplatform/rule/dto/RuleMutationContext.java`
- Create: `backend/src/main/java/com/worldcup/dataplatform/rule/dto/RuleQuery.java`
- Create: `backend/src/main/java/com/worldcup/dataplatform/rule/dto/RuleResponse.java`

- [ ] **Step 1: Create Flyway migration**

Create `system_rules` with a unique `rule_code`, indexed `rule_type` and `enabled`, `rule_config JSON NOT NULL`, and `version INT DEFAULT 1`. Add `rule:read` and `rule:write` permissions for super admin.

- [ ] **Step 2: Create model and DTO records**

Use `String ruleConfig` in the persistence model and `Object ruleConfig` at API boundaries so JSON objects can round-trip through Jackson.

- [ ] **Step 3: Create native MyBatis mapper**

Implement `insert`, `update`, `selectById`, `selectByRuleCode`, `countByQuery`, and `selectPage` with optional filters for type, enabled, and keyword.

### Task 3: Service And Controller

**Files:**
- Create: `backend/src/main/java/com/worldcup/dataplatform/rule/service/RuleService.java`
- Create: `backend/src/main/java/com/worldcup/dataplatform/rule/controller/RuleController.java`

- [ ] **Step 1: Implement `RuleService`**

Validate required fields, serialize rule config with `ObjectMapper`, reject duplicate rule codes with `ErrorCode.CONFLICT`, return missing rules with `ErrorCode.NOT_FOUND`, increment version on update and enable-state changes, and record audit actions `rule:create`, `rule:update`, `rule:enable`, and `rule:disable`.

- [ ] **Step 2: Implement admin controller**

Expose:

```text
GET /api/admin/rules
GET /api/admin/rules/{ruleId}
POST /api/admin/rules
PUT /api/admin/rules/{ruleId}
PATCH /api/admin/rules/{ruleId}/enabled
```

Build mutation context from `AdminUserContext`, request IP, user agent, and `TraceIdHolder`.

### Task 4: Verification And Commit

**Files:**
- Verify all files above.

- [ ] **Step 1: Run focused tests**

```powershell
mvn -f backend\pom.xml '-Dtest=RuleServiceTests,RuleControllerTests' test
```

Expected: all rule tests pass.

- [ ] **Step 2: Run backend regression suite**

```powershell
mvn -f backend\pom.xml test
```

Expected: all backend tests pass.

- [ ] **Step 3: Run diff checks**

```powershell
rg -n ('TO' + 'DO|T' + 'BD|FIX' + 'ME') backend docs/superpowers/plans/2026-06-13-backend-rule-service.md
git diff --check
```

Expected: no unfinished markers in edited files and no whitespace errors.

- [ ] **Step 4: Commit and push**

```powershell
git add backend docs/superpowers/plans/2026-06-13-backend-rule-service.md
git commit -m "feat: add backend rule service"
git push origin main
```
