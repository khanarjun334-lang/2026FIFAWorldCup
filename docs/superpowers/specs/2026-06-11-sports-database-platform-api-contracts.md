# 赛事数据库平台：实现级 API 契约

**版本**：v1.0  
**依赖文档**：
- `2026-06-11-sports-database-platform-api-spec.md`
- `2026-06-11-sports-database-platform-database-schema.md`
- `2026-06-11-sports-database-platform-publish-snapshot.md`
- `2026-06-11-sports-database-platform-sync-jobs-design.md`
- `2026-06-11-sports-database-platform-security-observability.md`

**用途**：给后端、前端、测试直接使用的实现级契约，强调幂等、签名、批次、回滚、错误码和字段结构。

---

## 1. 设计目标

1. 接口可以直接用于联调。
2. 写操作支持幂等。
3. 内部接口支持签名。
4. 发布与回滚按批次与快照操作。
5. 错误码统一。
6. v1.0 与 v1.1 边界清晰。

---

## 2. 通用请求头

| Header | 必填 | 说明 |
|---|---|---|
| `Authorization` | 是 | 后台与内部服务鉴权 |
| `X-Request-Id` | 是 | 请求唯一 ID，用于日志、链路追踪与审计关联 |
| `Idempotency-Key` | 关键写接口必填 | 幂等键，发布、回滚、同步、补偿、审核动作必须携带 |
| `X-Signature` | 内部接口必填 | 签名 |
| `X-Timestamp` | 内部接口必填 | 时间戳 |
| `X-Nonce` | 内部接口必填 | 随机串 |
| `X-Actor` | 后台写接口必填 | 操作人标识 |

### 2.1 强制幂等接口

以下接口必须校验 `Idempotency-Key`，重复请求应返回同一业务结果或明确返回 `IDEMPOTENCY_DUPLICATE`：

- 审核通过、驳回、要求补证
- 发布审核结果
- 回滚发布版本
- 触发同步任务
- 同步状态上报
- 人工补偿、死信重放
- 规则启用、禁用、发布

幂等键建议由 `业务动作 + 目标资源 + 操作批次 + 请求方` 生成。服务端需记录幂等键、请求摘要、响应摘要、创建时间和过期时间。

---

## 3. 通用响应结构

### 成功
```json
{
  "success": true,
  "code": "0",
  "message": "ok",
  "data": {},
  "traceId": "abc123"
}
```

### 失败
```json
{
  "success": false,
  "code": "CONFLICT",
  "message": "business conflict",
  "data": null,
  "traceId": "abc123"
}
```

---

## 4. v1.0 前台接口契约

### 4.1 获取赛事列表
**GET** `/api/public/competitions`

#### Response.data
```json
{
  "page": 1,
  "pageSize": 20,
  "total": 1,
  "list": [
    {
      "id": 1,
      "name": "2026 FIFA World Cup",
      "type": "WORLD_CUP",
      "season": "2026",
      "status": "ACTIVE"
    }
  ]
}
```

### 4.2 获取赛事详情
**GET** `/api/public/competitions/{competitionId}`

#### Response.data
```json
{
  "id": 1,
  "name": "2026 FIFA World Cup",
  "type": "WORLD_CUP",
  "season": "2026",
  "hostRegion": "USA/CAN/MEX",
  "status": "ACTIVE",
  "stageConfig": []
}
```

### 4.3 获取球队详情
**GET** `/api/public/teams/{teamId}`

#### Response.data
```json
{
  "id": 10,
  "competitionId": 1,
  "name": "Team A",
  "country": "Country A",
  "coachName": "Coach A",
  "formation": "4-3-3",
  "publishStatus": "PUBLISHED"
}
```

### 4.3.1 获取球队阵容
**GET** `/api/public/teams/{teamId}/squad`

#### Response.data
```json
{
  "teamId": 10,
  "formation": "4-3-3",
  "starters": [
    {
      "playerId": 100,
      "name": "Player A",
      "position": "Forward",
      "shirtNumber": 9,
      "profileScore": 86.5
    }
  ],
  "substitutes": [
    {
      "playerId": 101,
      "name": "Player B",
      "position": "Midfielder",
      "shirtNumber": 18,
      "profileScore": 78.0
    }
  ]
}
```

### 4.3.2 获取球队赛程
**GET** `/api/public/teams/{teamId}/schedule`

#### Response.data
```json
{
  "page": 1,
  "pageSize": 10,
  "total": 1,
  "list": [
    {
      "matchId": 1000,
      "competitionId": 1,
      "opponentTeamId": 11,
      "opponentName": "Team B",
      "homeAway": "HOME",
      "matchTime": "2026-06-12T19:00:00",
      "stageName": "Group Stage",
      "status": "SCHEDULED"
    }
  ]
}
```

### 4.4 获取球员详情
**GET** `/api/public/players/{playerId}`

#### Response.data
```json
{
  "id": 100,
  "name": "Player A",
  "country": "Country A",
  "position": "Forward",
  "currentClub": "Club A",
  "marketValue": 45000000,
  "marketValueCurrency": "EUR",
  "injuryStatus": "HEALTHY"
}
```

### 4.5 获取球员画像
**GET** `/api/public/players/{playerId}/profile`

#### Response.data
```json
{
  "playerId": 100,
  "speed": 86.5,
  "strength": 78.0,
  "passing": 81.0,
  "shooting": 84.0,
  "defending": 40.0,
  "aerial": 73.0,
  "dribbling": 88.0,
  "vision": 79.0,
  "positioning": 83.0,
  "tacticalFit": 82.0,
  "roleTags": ["冲击型边锋", "反击终结点"],
  "impactType": "STARTER"
}
```

### 4.5.1 获取球员证据摘要
**GET** `/api/public/players/{playerId}/evidence-summary`

#### Response.data
```json
{
  "playerId": 100,
  "publishedFactCount": 12,
  "sourceCount": 4,
  "lastPublishedAt": "2026-06-11T10:30:00",
  "facts": [
    {
      "factKey": "current_club",
      "summary": "Current club verified by official source",
      "sourceCount": 2,
      "publishState": "PUBLISHED"
    }
  ]
}
```

### 4.6 获取赛程列表
**GET** `/api/public/competitions/{competitionId}/matches`

#### Response.data
```json
{
  "page": 1,
  "pageSize": 20,
  "total": 1,
  "list": [
    {
      "id": 1000,
      "homeTeamId": 10,
      "awayTeamId": 11,
      "matchTime": "2026-06-12T19:00:00",
      "venue": "Stadium A",
      "status": "SCHEDULED"
    }
  ]
}
```

### 4.7 获取比赛详情
**GET** `/api/public/matches/{matchId}`

#### Response.data
```json
{
  "id": 1000,
  "competitionId": 1,
  "homeTeamId": 10,
  "awayTeamId": 11,
  "homeTeamName": "Team A",
  "awayTeamName": "Team B",
  "matchTime": "2026-06-12T19:00:00",
  "venue": "Stadium A",
  "stageName": "Group Stage",
  "status": "SCHEDULED",
  "score": null,
  "keyEvents": []
}
```

### 4.8 公共搜索
**GET** `/api/public/search`

#### Query
- `q`：搜索关键词，最少 2 个字符
- `types`：可选，逗号分隔，支持 `competition,team,player,match,venue`

#### Response.data
```json
{
  "list": [
    {
      "type": "TEAM",
      "id": 10,
      "title": "Team A",
      "subtitle": "Country A",
      "targetUrl": "/teams/10"
    }
  ]
}
```

---

## 5. v1.0 后台接口契约

### 5.1 创建赛事
**POST** `/api/admin/competitions`

#### Request.body
```json
{
  "name": "2026 FIFA World Cup",
  "type": "WORLD_CUP",
  "season": "2026",
  "hostRegion": "USA/CAN/MEX",
  "status": "ACTIVE"
}
```

### 5.2 创建球员
**POST** `/api/admin/players`

### 5.3 创建事实
**POST** `/api/admin/facts`

#### Request.body
```json
{
  "entityType": "PLAYER",
  "entityId": "100",
  "factKey": "current_club",
  "valueType": "OBJECT",
  "valueJson": {
    "value": "Club A",
    "confidence": 0.92
  }
}
```

### 5.4 为事实添加证据
**POST** `/api/admin/facts/{factId}/evidences`

#### Request.body
```json
{
  "sourceId": 1,
  "url": "https://example.com/article",
  "sourceTitle": "Official announcement",
  "excerpt": "..."
}
```

### 5.5 审核通过
**POST** `/api/admin/review-tasks/{taskId}/approve`

#### Request.body
```json
{
  "decisionNote": "Evidence verified"
}
```

### 5.6 发布
**POST** `/api/admin/publications/{factId}/publish`

#### Request.body
```json
{
  "publicationBatchId": "PUB-20260611-001",
  "approvalRecordId": 9001
}
```

### 5.7 回滚
**POST** `/api/admin/publications/{publicationBatchId}/rollback`

#### Request.body
```json
{
  "approvalRecordId": 9002,
  "reason": "Restore previous snapshot"
}
```

---

## 6. v1.0 内部接口契约

### 6.1 触发同步任务
**POST** `/api/internal/sync-jobs/{jobCode}/run`

#### Request.body
```json
{
  "jobBatchId": "SYNC-20260611-001",
  "idempotencyKey": "sourceA-player100-20260611",
  "sourceId": 1,
  "replayFromBatchId": null
}
```

### 6.2 同步上报
**POST** `/api/internal/sync-jobs/{jobId}/report`

#### Request.body
```json
{
  "status": "SUCCESS",
  "failureType": null,
  "errorMessage": null,
  "retryCount": 0
}
```

### 6.3 重建画像
**POST** `/api/internal/players/{playerId}/rebuild-profile`

#### Request.body
```json
{
  "templateCode": "FORWARD_DEFAULT"
}
```

### 6.4 重试同步任务
**POST** `/api/internal/sync-jobs/{jobId}/retry`

#### Request.body
```json
{
  "jobBatchId": "SYNC-20260611-001-RETRY",
  "reason": "Temporary source timeout recovered"
}
```

### 6.5 死信重放
**POST** `/api/internal/sync-jobs/{jobId}/dead-letter/replay`

#### Request.body
```json
{
  "replayFromBatchId": "SYNC-20260611-001",
  "jobBatchId": "SYNC-20260611-001-REPLAY",
  "reason": "Manual compensation after source data fix"
}
```

---

## 7. v1.1 接口边界说明

以下接口仅在 v1.1 开放：
- `/api/public/comparisons/teams`
- `/api/public/comparisons/players`
- `/api/public/comparisons/positions`
- 球队对比、位置 PK、替补分析相关的后台生成接口

v1.0 不应暴露这些接口给前端或联调用例。

---

## 8. 错误码表

| code | 说明 |
|---|---|
| `0` | 成功 |
| `BAD_REQUEST` | 参数错误 |
| `UNAUTHORIZED` | 未认证 |
| `FORBIDDEN` | 无权限 |
| `NOT_FOUND` | 资源不存在 |
| `CONFLICT` | 业务冲突 |
| `FACT_CONFLICT` | 事实冲突 |
| `REVIEW_REQUIRED` | 需人工审核 |
| `PUBLISH_FAILED` | 发布失败 |
| `ROLLBACK_FAILED` | 回滚失败 |
| `IDEMPOTENCY_DUPLICATE` | 幂等重复 |
| `SIGNATURE_INVALID` | 签名错误 |
| `SYNC_RETRYABLE` | 同步可重试 |
| `SYNC_DEADLETTER` | 同步进入死信 |

---

## 9. 联调建议

1. 所有写接口先按幂等键联调。
2. 内部接口先做签名验签。
3. 发布/回滚先走审批再执行。
4. 前台接口只读发布态，不接收待审态。

---

## 10. 总结

这份实现级 API 契约可以直接给后端、前端和测试并行使用。
它比普通接口清单更严格：
- 有固定请求头
- 有固定错误码
- 有 v1.0 / v1.1 边界
- 有发布/回滚批次语义
- 有幂等和同步任务契约
