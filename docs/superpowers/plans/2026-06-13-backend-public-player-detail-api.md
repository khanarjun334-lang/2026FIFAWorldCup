# Backend Public Player Detail API Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Add `GET /api/public/players/{playerId}` so public clients can read a player detail assembled from current published fact snapshots.

**Architecture:** Build a small player-specific public API layer on top of `PublicSnapshotService`. The service reads current snapshots for `PLAYER/{playerId}`, indexes them by `snapshotJson.factKey`, and maps supported fact keys into the contract fields without exposing source fact IDs or admin workflow data.

**Tech Stack:** Java 21, Spring Boot MVC, existing native MyBatis snapshot persistence, JUnit 5, MockMvc, H2 test schema.

---

### Task 1: RED Tests

**Files:**
- Create: `backend/src/test/java/com/worldcup/dataplatform/publicapi/PublicPlayerServiceTests.java`
- Create: `backend/src/test/java/com/worldcup/dataplatform/publicapi/PublicPlayerControllerTests.java`

- [ ] **Step 1: Write service aggregation test**

Create and publish current facts for `PLAYER/100`:

```java
name -> {"value": "Lionel Messi"}
country -> {"value": "Argentina"}
position -> {"value": "Forward"}
current_club -> {"value": "Inter Miami"}
market_value -> {"amount": 45000000, "currency": "EUR"}
injury_status -> {"value": "HEALTHY"}
```

Assert `PublicPlayerService.findById(100L)` returns `id=100`, mapped scalar fields, `marketValue=45000000`, and `marketValueCurrency=EUR`.

- [ ] **Step 2: Write not-found service test**

Assert `findById(404L)` throws `BusinessException` with `ErrorCode.NOT_FOUND` when no current player snapshots exist.

- [ ] **Step 3: Write controller public access test**

Call `GET /api/public/players/100` without a bearer token and assert the response contains mapped player fields and does not contain source fact IDs.

- [ ] **Step 4: Run RED**

```powershell
$env:JAVA_HOME='D:\Java\JDK21'
$env:Path="$env:JAVA_HOME\bin;$env:Path"
mvn -f backend\pom.xml '-Dtest=PublicPlayerServiceTests,PublicPlayerControllerTests' test
```

Expected: compile failure because `PublicPlayerService`, `PublicPlayerController`, and `PublicPlayerResponse` do not exist.

### Task 2: Public Player DTO And Service

**Files:**
- Create: `backend/src/main/java/com/worldcup/dataplatform/publicapi/dto/PublicPlayerResponse.java`
- Create: `backend/src/main/java/com/worldcup/dataplatform/publicapi/service/PublicPlayerService.java`

- [ ] **Step 1: Add response DTO**

Create `PublicPlayerResponse` with the API contract fields:

```java
Long id;
String name;
String country;
String position;
String currentClub;
BigDecimal marketValue;
String marketValueCurrency;
String injuryStatus;
```

- [ ] **Step 2: Implement aggregation service**

Use `PublicSnapshotService.findCurrentByEntity("PLAYER", String.valueOf(playerId))`, parse each snapshot payload as a map, and map known fact keys:

```text
name -> name
country -> country
position -> position
current_club -> currentClub
market_value.amount or market_value.value -> marketValue
market_value.currency -> marketValueCurrency
injury_status -> injuryStatus
```

Reject `null` or `< 1` player IDs with `ErrorCode.BAD_REQUEST`.

### Task 3: Public Player Controller

**Files:**
- Create: `backend/src/main/java/com/worldcup/dataplatform/publicapi/controller/PublicPlayerController.java`

- [ ] **Step 1: Add route**

Expose:

```text
GET /api/public/players/{playerId}
```

Return `ApiResponse<PublicPlayerResponse>`.

### Task 4: Verification And Commit

**Files:**
- All files above

- [ ] **Step 1: Run focused tests**

```powershell
$env:JAVA_HOME='D:\Java\JDK21'
$env:Path="$env:JAVA_HOME\bin;$env:Path"
mvn -f backend\pom.xml '-Dtest=PublicPlayerServiceTests,PublicPlayerControllerTests' test
```

- [ ] **Step 2: Run full backend tests**

```powershell
mvn -f backend\pom.xml test
```

- [ ] **Step 3: Static checks**

```powershell
rg -n "T(O)DO|T(B)D|F(I)XME" backend docs/superpowers/plans/2026-06-13-backend-public-player-detail-api.md
git diff --check
```

- [ ] **Step 4: Commit and push**

```powershell
git add backend docs/superpowers/plans/2026-06-13-backend-public-player-detail-api.md
git commit -m "feat: add public player detail api"
git push origin main
```
