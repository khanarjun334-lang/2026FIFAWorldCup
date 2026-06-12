# 赛事数据库平台：接口清单详细文档

**版本**：v1.0  
**依赖文档**：
- `2026-06-11-sports-database-platform-prd.md`
- `2026-06-11-sports-database-platform-prd-appendix.md`
- `2026-06-11-sports-database-platform-page-prototype.md`
- `2026-06-11-sports-database-platform-database-schema.md`
- `2026-06-11-sports-database-platform-tech-architecture.md`

**用途**：定义前后端接口边界、请求响应、核心资源与业务动作，供后端开发联调使用。

---

## 1. 接口设计原则

1. **前台与后台接口分离**
   - 前台仅读发布层接口
   - 后台使用管理接口处理审核、采集与配置

2. **资源与动作分层**
   - 查询类接口以资源为主
   - 审核、发布、冲突处理以动作接口为主

3. **统一分页与错误格式**
   - 所有列表接口统一分页参数
   - 统一返回码与错误结构

4. **支持多赛事**
   - 所有接口必须支持 `competitionId` 或赛事上下文过滤

---

## 2. 通用约定

### 2.1 基础路径
建议将接口划分为三类：
- `/api/public/**`：前台发布层接口
- `/api/admin/**`：后台管理接口
- `/api/internal/**`：内部服务调用接口

### 2.2 幂等与签名约定
- 普通后台写接口建议支持 `Idempotency-Key` 请求头
- 审核、发布、回滚、同步、补偿、死信重放、规则启停等关键写接口必须校验 `Idempotency-Key`
- 内部接口必须支持 `X-Signature`、`X-Timestamp`、`X-Nonce`
- 回滚与发布类接口必须携带批次标识
- 所有请求建议携带 `X-Request-Id` 或由网关注入 `traceId`

### 2.3 错误码约定
建议统一错误码：
- `0`：成功
- `BAD_REQUEST`：参数错误
- `UNAUTHORIZED`：未认证
- `FORBIDDEN`：无权限
- `NOT_FOUND`：资源不存在
- `CONFLICT`：业务冲突
- `FACT_CONFLICT`：事实冲突
- `REVIEW_REQUIRED`：需人工审核
- `PUBLISH_FAILED`：发布失败
- `ROLLBACK_FAILED`：回滚失败
- `IDEMPOTENCY_DUPLICATE`：幂等请求重复
- `SIGNATURE_INVALID`：签名错误
- `SYNC_RETRYABLE`：采集失败可重试
- `SYNC_DEADLETTER`：采集失败进入死信

### 2.4 通用响应结构
```json
{
  "success": true,
  "code": "0",
  "message": "ok",
  "data": {},
  "traceId": "xxx"
}
```

### 2.3 分页结构
```json
{
  "page": 1,
  "pageSize": 20,
  "total": 100,
  "list": []
}
```

### 2.4 错误结构
```json
{
  "success": false,
  "code": "FACT_CONFLICT",
  "message": "fact has conflicting evidences",
  "traceId": "xxx"
}
```

---

## 3. 前台发布层接口

## 3.1 赛事相关

### 3.1.1 获取赛事列表
**GET** `/api/public/competitions`

#### 请求参数
- `type`：赛事类型（可选）
- `status`：赛事状态（可选）
- `season`：赛季（可选）

#### 响应数据
- 赛事基础信息
- 状态
- 主办地区

---

### 3.1.2 获取赛事详情
**GET** `/api/public/competitions/{competitionId}`

#### 响应数据
- 赛事基本信息
- 阶段配置
- 参赛队伍摘要
- 赛程摘要

---

### 3.1.3 获取赛事队伍列表
**GET** `/api/public/competitions/{competitionId}/teams`

#### 响应数据
- 球队列表
- 队徽
- 国家/地区
- 主教练
- 状态

---

### 3.1.4 获取赛事赛程列表
**GET** `/api/public/competitions/{competitionId}/matches`

#### 请求参数
- `stageName`：阶段筛选
- `date`：日期筛选
- `status`：比赛状态筛选

#### 响应数据
- 比赛时间
- 主客队
- 比分
- 场地
- 阶段
- 关键事件

---

## 3.2 球队相关

### 3.2.1 获取球队详情
**GET** `/api/public/teams/{teamId}`

#### 响应数据
- 球队基础信息
- 赛事归属
- 教练
- 阵型
- 发布状态

---

### 3.2.2 获取球队阵容
**GET** `/api/public/teams/{teamId}/squad`

#### 响应数据
- 首发球员列表
- 替补球员列表
- 每位球员的基础资料摘要

---

### 3.2.3 获取球队赛程
**GET** `/api/public/teams/{teamId}/schedule`

#### 响应数据
- 对阵列表
- 时间
- 阶段
- 比赛状态

---

## 3.3 球员相关

### 3.3.1 获取球员详情
**GET** `/api/public/players/{playerId}`

#### 响应数据
- 球员基础信息
- 海报
- 荣誉
- 履历
- 身价
- 状态

---

### 3.3.2 获取球员画像
**GET** `/api/public/players/{playerId}/profile`

#### 响应数据
- 能力维度分值
- 角色标签
- 战术适配度
- 影响类型

---

### 3.3.3 获取球员证据摘要
**GET** `/api/public/players/{playerId}/evidence-summary`

#### 响应数据
- 事实摘要
- 证据来源数量
- 审核状态摘要

#### 说明
仅返回已发布事实的摘要，不暴露待审详情。

---

## 3.4 对比相关

### 3.4 对比相关
#### 状态
v1.1 才启用。v1.0 不提供对比相关前台接口。

### 3.4.1 获取球队对比报告
**GET** `/api/public/comparisons/teams`

#### 请求参数
- `leftTeamId`
- `rightTeamId`
- `position`（可选）

#### 响应数据
- 球队整体对比摘要
- 关键位置差异
- 结论

---

### 3.4.2 获取球员 PK 对比
**GET** `/api/public/comparisons/players`

#### 请求参数
- `leftPlayerId`
- `rightPlayerId`
- `position`

#### 响应数据
- 双方评分
- 维度对比
- 对位结论

---

### 3.4.3 获取位置对位报告
**GET** `/api/public/comparisons/positions`

#### 请求参数
- `leftTeamId`
- `rightTeamId`
- `position`

#### 响应数据
- 位置对位球员
- 双方能力数据
- 战术结论

---

## 4. 后台管理接口

## 4.1 赛事管理

### 4.1.1 创建赛事
**POST** `/api/admin/competitions`

### 4.1.2 更新赛事
**PUT** `/api/admin/competitions/{competitionId}`

### 4.1.3 删除赛事
**DELETE** `/api/admin/competitions/{competitionId}`

### 4.1.4 查询赛事列表
**GET** `/api/admin/competitions`

---

## 4.2 球队管理

### 4.2.1 创建球队
**POST** `/api/admin/teams`

### 4.2.2 更新球队
**PUT** `/api/admin/teams/{teamId}`

### 4.2.3 查询球队列表
**GET** `/api/admin/teams`

### 4.2.4 关联球员到球队
**POST** `/api/admin/teams/{teamId}/players`

### 4.2.5 删除球队球员关联
**DELETE** `/api/admin/teams/{teamId}/players/{playerId}`

---

## 4.3 球员管理

### 4.3.1 创建球员
**POST** `/api/admin/players`

### 4.3.2 更新球员
**PUT** `/api/admin/players/{playerId}`

### 4.3.3 查询球员列表
**GET** `/api/admin/players`

### 4.3.4 更新球员画像
**PUT** `/api/admin/players/{playerId}/profile`

### 4.3.5 上传球员海报
**POST** `/api/admin/players/{playerId}/poster`

---

## 4.4 事实管理

### 4.4.1 创建事实
**POST** `/api/admin/facts`

### 4.4.2 查询事实列表
**GET** `/api/admin/facts`

### 4.4.3 查询事实详情
**GET** `/api/admin/facts/{factId}`

### 4.4.4 更新事实状态
**PUT** `/api/admin/facts/{factId}/state`

---

## 4.5 证据管理

### 4.5.1 为事实添加证据
**POST** `/api/admin/facts/{factId}/evidences`

### 4.5.2 查询事实证据列表
**GET** `/api/admin/facts/{factId}/evidences`

### 4.5.3 标记证据冲突
**PUT** `/api/admin/evidences/{evidenceId}/conflict`

---

## 4.6 审核管理

### 4.6.1 查询待审队列
**GET** `/api/admin/review-tasks`

### 4.6.2 查询审核任务详情
**GET** `/api/admin/review-tasks/{taskId}`

### 4.6.3 审核通过
**POST** `/api/admin/review-tasks/{taskId}/approve`

### 4.6.4 审核驳回
**POST** `/api/admin/review-tasks/{taskId}/reject`

### 4.6.5 要求补证
**POST** `/api/admin/review-tasks/{taskId}/request-evidence`

### 4.6.6 合并事实
**POST** `/api/admin/review-tasks/{taskId}/merge`

---

## 4.7 发布管理

### 4.7.1 查询发布记录
**GET** `/api/admin/publications`

### 4.7.2 发布审核结果
**POST** `/api/admin/publications/{factId}/publish`

### 4.7.3 回滚发布版本
**POST** `/api/admin/publications/{publicationBatchId}/rollback`

#### 说明
回滚以发布批次和快照为单位，不按单条 publicationId 直接回滚。

---

## 4.8 来源与规则管理

### 4.8.1 查询来源列表
**GET** `/api/admin/sources`

### 4.8.2 新增来源
**POST** `/api/admin/sources`

### 4.8.3 更新来源
**PUT** `/api/admin/sources/{sourceId}`

### 4.8.4 查询规则列表
**GET** `/api/admin/rules`

### 4.8.5 更新规则
**PUT** `/api/admin/rules/{ruleId}`

### 4.8.6 发布/回滚审批
**POST** `/api/admin/approvals`

#### 说明
发布和回滚建议增加 maker-checker 流程，审批记录需落库。

---

## 5. 内部接口

### 5.1 采集任务触发
**POST** `/api/internal/sync-jobs/{jobCode}/run`

### 5.2 同步状态上报
**POST** `/api/internal/sync-jobs/{jobId}/report`

### 5.3 自动生成对比报告（v1.1）
**POST** `/api/internal/comparisons/generate`

### 5.4 画像重算
**POST** `/api/internal/players/{playerId}/rebuild-profile`

### 5.5 重试同步任务
**POST** `/api/internal/sync-jobs/{jobId}/retry`

### 5.6 死信重放
**POST** `/api/internal/sync-jobs/{jobId}/dead-letter/replay`

---

## 6. 请求示例

### 6.1 球员详情接口响应示例
```json
{
  "success": true,
  "code": "0",
  "message": "ok",
  "data": {
    "id": "p_1001",
    "name": "Sample Player",
    "position": "Forward",
    "currentClub": "Sample Club",
    "marketValue": 45000000,
    "posterUrl": "https://...",
    "honors": [],
    "careerHistory": []
  },
  "traceId": "abc123"
}
```

---

## 7. 接口权限建议

- `/api/public/**`：游客可访问，或经缓存鉴权
- `/api/admin/**`：需要后台管理权限
- `/api/internal/**`：仅服务间调用

---

## 8. 版本与兼容建议

1. 接口版本建议从 v1 起步，后续可按 URI 或 Header 管理版本。
2. 前台接口应保持向后兼容，避免字段频繁破坏。
3. 后台接口可以更灵活，但必须记录审计日志。

---

## 9. 总结

这份接口清单的目标是为“赛事数据库平台”建立清晰的前后端边界：
- 前台负责展示已发布数据
- 后台负责数据采集、审核、发布和配置
- 内部接口负责任务触发与分析计算

后续如果继续细化，可以基于本文件继续输出：
- 每个接口的请求/响应字段级定义
- OpenAPI/Swagger 文档
- Mock 数据字典
