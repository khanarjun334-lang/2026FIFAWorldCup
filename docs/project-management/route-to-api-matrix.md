# Route-to-API 冻结矩阵

日期：2026-06-16

本文档对应排期 BE-C02，用来冻结 v1.0 前端路由、后端 Controller、OpenAPI 草案和后台 RBAC 权限的对应关系。前端接入真实 API、后端新增 Controller、OpenAPI 扩展或权限码调整时，必须同步更新本文档。

## 冻结规则

- OpenAPI 只记录当前已经实现且有 Controller 映射的路径，不能提前写入未实现接口。
- 前端 v1.0 页面只能接入本文档标记为 `Ready` 或 `Partial` 且已实现的 API。
- 浏览器端不能直接调用 `/api/internal/**`；内部接口只允许服务端到服务端使用 Bearer token + HMAC + nonce。
- `/api/admin/**` 必须经过 Bearer token + RBAC；未匹配权限规则的后台接口默认拒绝。
- 新增页面路由、API 路径、权限码或发布态读取模型时，必须同步更新本文档、OpenAPI 草案和相关测试。

## 状态说明

| 状态 | 含义 |
| --- | --- |
| `Ready` | 页面需要的主要后端接口已经存在，权限边界清晰，可以进入真实 API 联调。 |
| `Partial` | 部分接口已存在，但仍缺少聚合、详情、操作或页面专用接口。 |
| `Gap` | 当前页面核心接口尚未实现，不能按设计稿完成真实联调。 |
| `Static shell` | 当前只能保留静态壳或本地假数据，不应对外声明已完成联调。 |

## 公开站点路由

| 前端路由 | 页面/场景 | 状态 | 已实现 API | 仍缺接口/任务 | 认证与权限 | 备注 |
| --- | --- | --- | --- | --- | --- | --- |
| `/` | 公开首页 | `Partial` | `GET /api/public/competitions`, `GET /api/public/dictionaries`, `GET /api/public/search` | 首页聚合卡片 API。 | 无认证，只读发布态。 | 赛事列表和搜索都必须来自发布快照，不能读当前态底表。 |
| `/competitions/:competitionId` | 赛事详情 | `Partial` | `GET /api/public/competitions/{competitionId}`, `GET /api/public/competitions/{competitionId}/matches` | 参赛队伍、统计摘要。对应 BE-P02。 | 无认证，只读发布态。 | 详情和赛事维度赛程均从发布快照聚合读取。 |
| `/teams/:teamId` | 球队详情 | `Ready` | `GET /api/public/teams/{teamId}`, `GET /api/public/teams/{teamId}/squad`, `GET /api/public/teams/{teamId}/schedule` | 无 | 无认证，只读发布态。 | 球队详情、阵容和球队赛程均从发布快照聚合读取；缺失阵容或赛程返回结构化空态。 |
| `/players/:playerId` | 球员详情 | `Ready` | `GET /api/public/players/{playerId}` | 无 | 无认证，只读发布态。 | 球员详情从发布快照聚合读取，覆盖当前俱乐部、身价、伤停、画像空态、角色标签、能力指标和证据摘要空态。 |
| `/matches` | 赛程列表 | `Ready` | `GET /api/public/matches`, `GET /api/public/competitions/{competitionId}/matches`, `GET /api/public/teams/{teamId}/schedule` | 无 | 无认证，只读发布态。 | 全局、赛事维度和球队维度赛程均从发布快照读取。 |
| `/matches/:matchId` | 比赛详情 | `Ready` | `GET /api/public/matches/{matchId}` | 无 | 无认证，只读发布态。 | 比赛详情包含双方球队、开赛时间、场馆、阶段、状态、比分和事件空态。 |

## 后台路由

| 前端路由 | 页面/场景 | 状态 | 已实现 API | 权限要求 | 仍缺接口/任务 | 备注 |
| --- | --- | --- | --- | --- | --- | --- |
| `/admin/login` | 后台登录 | `Ready` | `POST /api/admin/auth/login` | 无登录态要求 | 无 | 登录成功后前端保存 Bearer token。 |
| `/admin` | 后台概览 | `Partial` | `GET /api/admin/auth/me`, `GET /api/admin/sync-jobs`, `GET /api/admin/review-tasks`, `GET /api/admin/publications`, `GET /api/admin/audit-logs` | 登录态；`sync:read`, `review:read`, `publication:read`, `audit:read` | 后台 dashboard 聚合 API。 | 可先由多个现有接口组合，但需要处理部分权限缺失时的降级展示。 |
| `/admin/data-operations` | 数据运营总览 | `Partial` | `GET /api/admin/sync-jobs`, `GET /api/admin/sources`, `GET /api/admin/review-tasks` | `sync:read`, `source:read`, `review:read` | 运营聚合指标 API。 | 当前适合作为列表组合页，不应承诺聚合指标完整。 |
| `/admin/ingestion/tasks` | 同步任务列表 | `Ready` | `GET /api/admin/sync-jobs`, `GET /api/admin/sync-jobs/{jobId}` | `sync:read` | 无 | 浏览器端只读任务状态。 |
| `/admin/ingestion/runs/:runId` | 同步运行详情 | `Ready` | `GET /api/admin/sync-jobs/{jobId}`, `POST /api/admin/sync-jobs/{jobId}/retry`, `POST /api/admin/sync-jobs/{jobId}/dead-letter/replay` | `sync:read`, `sync:write` | 无 | 浏览器端通过 admin 代理执行 retry/replay；`/api/internal/**` 仍只允许服务端签名调用。 |
| `/admin/reviews` | 审核任务列表 | `Ready` | `GET /api/admin/review-tasks`, `POST /api/admin/review-tasks` | `review:read`, `review:write` | 无 | 新建审核任务需要结合事实选择器。 |
| `/admin/reviews/:reviewId` | 审核详情 | `Ready` | `GET /api/admin/review-tasks/{taskId}`, `POST /api/admin/review-tasks/{taskId}/approve`, `POST /api/admin/review-tasks/{taskId}/reject`, `POST /api/admin/review-tasks/{taskId}/request-evidence`, `GET /api/admin/facts/{factId}`, `GET /api/admin/facts/{factId}/evidences` | `review:read`, `review:write`, `fact:read`, `evidence:read` | 无 | 审核动作必须写入审计日志。 |
| `/admin/conflicts` | 证据冲突处理 | `Ready` | `GET /api/admin/evidences/conflicts`, `GET /api/admin/evidences/{evidenceId}`, `PUT /api/admin/evidences/{evidenceId}/conflict` | `evidence:read`, `evidence:write` | 无 | 冲突专用列表固定 `conflict=true`，支持 `factId`、`sourceId`、`keyword` 和分页筛选。 |
| `/admin/entities` | 实体管理总览 | `Partial` | `GET /api/admin/entities/{entityType}`, `POST /api/admin/entities/{entityType}` | `fact:read`, `fact:write` | 实体合并、别名、关系图等高级治理能力。 | BE-E01 第一版已支持 competition/team/player/match 的字段白名单、关键词列表和草稿事实创建。 |
| `/admin/competitions/:competitionId` | 后台赛事编辑 | `Ready` | `GET /api/admin/entities/competition/{competitionId}`, `PUT /api/admin/entities/competition/{competitionId}` | `fact:read`, `fact:write` | 无 | 不直接写 `competitions` 底表；更新会追加 PENDING/DRAFT 事实，等待审核发布。 |
| `/admin/teams/:teamId` | 后台球队编辑 | `Ready` | `GET /api/admin/entities/team/{teamId}`, `PUT /api/admin/entities/team/{teamId}` | `fact:read`, `fact:write` | 无 | 与公开球队 projection 保持 facts -> review -> publication 链路一致。 |
| `/admin/players/:playerId` | 后台球员编辑 | `Ready` | `GET /api/admin/entities/player/{playerId}`, `PUT /api/admin/entities/player/{playerId}` | `fact:read`, `fact:write` | 无 | 支持身份、俱乐部、身价、伤停、画像、角色标签、能力指标和证据摘要字段。 |
| `/admin/matches/:matchId` | 后台比赛编辑 | `Ready` | `GET /api/admin/entities/match/{matchId}`, `PUT /api/admin/entities/match/{matchId}` | `fact:read`, `fact:write` | 无 | 支持赛程、双方球队、场馆、阶段、状态、比分和事件字段。 |
| `/admin/evidence` | 证据管理 | `Ready` | `GET /api/admin/evidences`, `GET /api/admin/evidences/{evidenceId}`, `GET /api/admin/facts/{factId}/evidences`, `POST /api/admin/facts/{factId}/evidences`, `PUT /api/admin/evidences/{evidenceId}/conflict` | `evidence:read`, `evidence:write` | 无 | 证据新增必须绑定 fact。 |
| `/admin/sources` | 数据来源管理 | `Ready` | `GET /api/admin/sources`, `GET /api/admin/sources/{sourceId}`, `POST /api/admin/sources`, `PUT /api/admin/sources/{sourceId}`, `PATCH /api/admin/sources/{sourceId}/enabled` | `source:read`, `source:write` | 无 | 可进入真实 API 联调。 |
| `/admin/rules` | 规则管理 | `Ready` | `GET /api/admin/rules`, `GET /api/admin/rules/{ruleId}`, `POST /api/admin/rules`, `PUT /api/admin/rules/{ruleId}`, `PATCH /api/admin/rules/{ruleId}/enabled` | `rule:read`, `rule:write` | 无 | 可进入真实 API 联调。 |
| `/admin/publication` | 发布管理 | `Ready` | `GET /api/admin/publications`, `POST /api/admin/publications/{factId}/publish`, `POST /api/admin/publications/{publicationBatchId}/rollback` | `publication:read`, `publication:publish`, `publication:rollback` | 发布前校验增强。 | 发布后公开 API 读取发布快照。 |
| `/admin/audit` | 审计日志 | `Ready` | `GET /api/admin/audit-logs`, `GET /api/admin/audit-logs/{auditLogId}`, `GET /api/admin/audit-logs/export` | `audit:read` | 无 | 详情返回完整不可变审计记录；导出按当前筛选生成 CSV。 |
| `/admin/users` | 用户、角色、权限只读管理 | `Partial` | `GET /api/admin/users`, `GET /api/admin/roles`, `GET /api/admin/permissions` | `user:read`, `role:read`, `permission:read` | 用户创建、禁用、角色绑定接口。 | BE-S03 已冻结默认管理员策略，但用户管理仍偏只读。 |
| `/admin/settings` | 系统设置 | `Static shell` | `GET /api/admin/dictionaries`, `GET /api/admin/dictionaries/grouped` | `dictionary:read` | 系统配置、环境策略、告警配置 API。 | 当前只能展示字典和静态配置说明。 |

## API-only 接口

| API | 用途 | 调用方 | 认证/权限 | 备注 |
| --- | --- | --- | --- | --- |
| `GET /api/health` | 健康检查 | 运维、后台概览可读 | 无认证 | 不承载业务健康详情。 |
| `GET /api/public/snapshots` | 发布快照列表 | 后台排查、只读诊断 | 无认证，只读发布态 | typed 公开页面优先使用 typed public API。 |
| `GET /api/public/snapshots/{entityType}/{entityId}` | 单实体发布快照 | 后台排查、只读诊断 | 无认证，只读发布态 | 不能作为球队、比赛等正式页面接口替代品。 |
| `GET /api/public/snapshots/{entityType}/{entityId}/facts` | 单实体已发布事实 | 公开证据摘要、诊断 | 无认证，只读发布态 | 可以作为证据摘要的数据来源。 |
| `GET /api/admin/projection-integrity/public` | 公开投影完整性检查 | 后台排查、测试和 staging 巡检 | Bearer token + `fact:read` | 只读当前发布快照，检查球员俱乐部/身价、球队阵容和比赛赛程，并输出实体、字段、来源批次和无效引用。 |
| `POST /api/internal/sync-jobs/{jobCode}/run` | 触发内部同步任务 | 后端服务、调度器 | Bearer token + HMAC + nonce | 浏览器端禁止直连。 |
| `POST /api/internal/sync-jobs/{jobId}/report` | 上报同步结果 | 后端服务、worker | Bearer token + HMAC + nonce | 签名覆盖 method/path/query/body hash。 |
| `POST /api/internal/sync-jobs/{jobId}/retry` | 内部重试 | 后端服务、worker | Bearer token + HMAC + nonce | 浏览器端禁止直连；后台按钮使用 `POST /api/admin/sync-jobs/{jobId}/retry`。 |
| `POST /api/internal/sync-jobs/{jobId}/dead-letter/replay` | 死信重放 | 后端服务、worker | Bearer token + HMAC + nonce | 浏览器端禁止直连；后台按钮使用 `POST /api/admin/sync-jobs/{jobId}/dead-letter/replay`。 |

## RBAC 权限码摘要

| 权限码 | 覆盖接口 |
| --- | --- |
| `user:read` | `GET /api/admin/users` |
| `role:read` | `GET /api/admin/roles` |
| `permission:read` | `GET /api/admin/permissions` |
| `dictionary:read` | `GET /api/admin/dictionaries`, `GET /api/admin/dictionaries/grouped` |
| `audit:read` | `GET /api/admin/audit-logs`, `GET /api/admin/audit-logs/{auditLogId}`, `GET /api/admin/audit-logs/export` |
| `source:read` / `source:write` | 数据来源读取与写入接口 |
| `sync:read` / `sync:write` | 同步任务后台读取、retry 和 dead-letter replay 代理接口 |
| `approval:read` / `approval:write` | 审批接口 |
| `rule:read` / `rule:write` | 规则读取与写入接口 |
| `fact:read` / `fact:write` | 事实读取、状态变更与公开投影完整性检查接口 |
| `evidence:read` / `evidence:write` | 证据读取、绑定与冲突标记接口 |
| `review:read` / `review:write` | 审核任务读取与动作接口 |
| `publication:read` / `publication:publish` / `publication:rollback` | 发布列表、发布和回滚接口 |

## 当前联调阻断

1. OpenAPI 当前是已实现 Controller 子集，不能用于生成完整 v1.0 客户端；客户端生成前需要按本文档逐项补齐。
2. 前端当前仍以路由壳和静态 UI 为主，真实 API 接入应优先从 `Ready` 页面开始，避免在 `Gap` 页面堆临时适配层。
3. 实体管理总览的合并、别名和关系图仍未实现；当前 BE-E01 第一版覆盖核心实体可查可改。
