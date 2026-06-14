# 2026 FIFA World Cup Data Platform：架构选型冻结

**日期**：2026-06-13
**范围**：v1.0 开发执行与 v1.1 扩展边界
**约束**：本文只约束开发计划、架构边界和验收标准，不授权修改业务代码。

## 1. 当前项目判断

仓库当前已经不是单纯工程骨架。

后端已经具备：

- 统一响应、请求追踪、异常处理、分页、ID 生成、MyBatis 配置。
- 后台认证、Token、角色、权限、用户查询。
- 字典、审计日志、来源、同步任务、事实、证据、审核任务、审批、发布、规则。
- 公开快照读取和公开球员详情读取。
- `V1` 到 `V11` 的 Flyway 迁移。
- 覆盖主要模块的 Controller 和 Service 测试。

前端已经具备：

- React + Vite + TypeScript 工程。
- 首页、赛事、球队、球员、赛程、后台的路由壳。
- 基础 CSS 布局和健康检查 API Client。

主要缺口：

- OpenAPI 未同步当前控制器。
- 前端尚未接入真实业务 API。
- 后端缺少覆盖全部 v1.0 页面需求的类型化公开读接口。
- RBAC 数据模型已存在，但后台接口级权限校验需要明确实现和测试。
- `/api/internal/**` 同步任务写接口必须在部署前冻结签名与防重放策略。
- 当前 `publication_snapshots` 唯一键按 `publication_batch_id + entity_type + entity_id` 限制，会阻止同一发布批次内发布同一实体的多个 fact。
- `/api/public/snapshots/{entityType}/{entityId}` 目前只返回一条 current snapshot，不能被前端理解为实体完整快照。

## 2. 架构决策

### AD-01 后端运行时

v1.0 继续使用 **Java 21 + Spring Boot 3.3.x + Maven**。

原因：

- 当前代码、测试和本地运行方式已经基于该组合。
- Spring Boot 足以覆盖后台管理、公开读取、同步任务和运维端点。
- Java 21 是当前后端要求的 LTS 版本。

### AD-02 后端形态

v1.0 继续采用 **模块化单体**，不拆微服务。

模块职责冻结如下：

| 包 | 职责 |
| --- | --- |
| `auth` | 后台认证、角色、权限、Token 生命周期。 |
| `source` | 数据来源配置、可信度、启停。 |
| `sync` | 同步任务运行、上报、重试、死信重放。 |
| `fact` | 结构化事实创建、查询、状态流转。 |
| `evidence` | 证据绑定、查询、冲突标记。 |
| `review` | 审核任务队列和审核动作。 |
| `approval` | 高风险动作的审批记录。 |
| `publication` | 发布批次、快照、回滚。 |
| `publicapi` | 面向前台的发布态只读 API。 |
| `audit` | 后台关键操作审计。 |
| `rule` | 系统规则配置。 |
| `dictionary` | 字典、状态枚举、标签。 |
| `common` | 响应、异常、追踪、分页、ID 等通用能力。 |

微服务拆分推迟到 v1.0 验证稳定流量、团队边界和部署压力之后。

### AD-03 数据与持久化

v1.0 使用 **MySQL 8.0 + Flyway + MyBatis**。

执行规则：

- 生产结构以 Flyway 迁移为准。
- H2 测试库可用于快速测试，但不能作为唯一 schema 验证。
- MyBatis XML Mapper 继续沿用当前代码风格。
- 外键约束不足的地方必须通过服务校验、完整性测试或明确的迁移决策补偿。

强制质量门槛：

- 上 staging 前增加 MySQL 兼容环境的 Flyway 全量迁移验证。

### AD-04 公开读取模型

公开站点以 **发布快照** 为数据源，但前端应调用 **类型化公开页面 API**。

规则：

- `publication_snapshots` 是发布态事实的核心存储。
- 前端页面不直接解析所有通用快照 JSON。
- 后端需要为 v1.0 页面提供类型化 API：赛事、球队、球员、赛程、证据摘要、搜索。
- 通用快照 API 保留给调试、后台预览和兜底读取。
- 发布快照必须支持同一批次内同一实体的多个事实，建议显式增加 `fact_key` 维度，并将唯一约束调整为 `publication_batch_id + entity_type + entity_id + fact_key`。
- 在聚合实体快照接口完成前，前端不得把 `/api/public/snapshots/{entityType}/{entityId}` 当作完整实体数据源；需要使用 `/facts` 列表接口或类型化公开 API。

这样可以让前端稳定开发，同时保证公开页只展示审核发布后的数据。

### AD-05 后台治理模型

所有 `/api/admin/**` 使用 **Bearer Token + RBAC + 审计日志**。

规则：

- 登录、退出保留在 `/api/admin/auth`。
- 后台读接口必须有有效 Token。
- 后台写接口必须有有效 Token 和具体权限。
- 发布、回滚、来源/规则修改、审核决策、审批决策必须写审计。
- 危险动作必须有幂等键和二次确认信息。

### AD-06 内部接口安全

`/api/internal/**` 使用 **签名请求 + 时间戳 + nonce 防重放**。

强制请求头：

- `X-Signature`
- `X-Timestamp`
- `X-Nonce`
- `X-Actor`
- 写动作使用 `Idempotency-Key`

如果签名校验和防重放未启用，部署层必须禁止公网访问 `/api/internal/**`。

### AD-07 前端技术栈

v1.0 使用 **React 18 + TypeScript + Vite + React Router**。

状态分层：

- 服务端状态：建议引入 TanStack Query，用于请求缓存、加载、错误、失效刷新。
- 客户端状态：Zustand 继续用于登录态、权限、UI 偏好、临时筛选。
- 后台表格：建议引入 TanStack Table，统一排序、分页、列配置。
- 图标：继续使用 lucide-react。
- 样式：设计 token + 局部 CSS/CSS Modules。Tailwind 只有在前端负责人确认能减少工作量且不割裂风格时才引入。

### AD-08 前端范围

v1.0 前台页面：

- 首页
- 赛事详情
- 球队详情
- 球员详情
- 赛程
- 比赛详情可作为条件项，取决于 M1 阶段 API 是否稳定

v1.0 后台页面：

- 登录
- 运营总览
- 采集任务和运行详情
- 审核队列和事实审核
- 冲突处理
- 证据库
- 来源管理
- 规则管理
- 发布管理
- 审计日志
- 用户与权限基础页

v1.1 才允许进入正式范围：

- 双队对比
- 位置 PK
- 替补影响力分析
- 监控报表
- 自动化工作流

### AD-09 API 契约权威顺序

在 `docs/openapi/openapi-v1.yaml` 同步前，联调权威顺序为：

1. 当前已实现 Controller 行为。
2. Controller/Service 测试。
3. `docs/superpowers/specs/2026-06-11-sports-database-platform-api-contracts.md`。
4. 经前后端负责人确认后的 OpenAPI。

OpenAPI 未完成同步前，不允许生成正式客户端，不允许对外交付。

### AD-10 发布策略

v1.0 按阶段推进：

1. 安全和契约冻结。
2. 类型化公开 API 完成。
3. 前台公开页联调。
4. 后台治理流程联调。
5. 端到端治理链路验证。
6. staging 加固。

v1.0 治理闭环稳定前，不允许引入 v1.1 分析能力。

## 3. v1.0 非目标

- Spring Cloud 微服务拆分。
- Kafka/RabbitMQ 事件总线。
- Elasticsearch 搜索基础设施。
- 复杂战术报告生成。
- 自动化工作流画布。
- 前台收藏、订阅、提醒、个性化账号。
- 支付、票务、会员系统。

## 4. 架构风险

| 风险 | 严重度 | 控制方式 |
| --- | --- | --- |
| `/api/internal/**` 可改变同步状态，缺少应用层签名校验。 | 高 | staging 前实现签名、防重放和测试。 |
| RBAC 数据存在，但接口级权限可能未强制执行。 | 高 | 增加权限拦截/注解和 forbidden 测试。 |
| 发布快照唯一键只按 batch+entity，阻止同批次发布同实体多 fact。 | 高 | 调整快照 schema、mapper、服务层冲突判断和回滚逻辑，加入多 fact 发布测试。 |
| OpenAPI 与控制器漂移。 | 高 | 前端生成客户端前必须完成同步。 |
| 单实体快照详情接口只 `LIMIT 1` 返回一条 fact snapshot，容易被误用为完整实体快照。 | 中 | 修正为聚合实体快照，或标记废弃并要求前端使用 `/facts`/类型化 API。 |
| H2 测试不证明 Flyway/MySQL 可执行。 | 中 | 增加 MySQL 兼容迁移验证。 |
| 前端路由壳未映射真实后端契约。 | 中 | M0 阶段冻结 route-to-api 矩阵。 |
| 旧文档存在过期状态描述。 | 中 | 以 `docs/project-management/` 作为当前交付管理层。 |

## 5. 验收证据

每个增量交付必须附带：

- 后端：使用 Java 21 执行 `$env:JAVA_HOME='D:\Java\JDK21'; $env:Path="$env:JAVA_HOME\bin;$env:Path"; mvn -f backend\pom.xml test`。
- 前端：在 `frontend/` 执行 `npm run build`。
- 契约：接口变更对应 OpenAPI 或 API 契约说明。
- UI：关键页面截图或 Playwright 验证记录。
- 安全：后台/内部写接口的认证、权限、幂等、审计说明。
