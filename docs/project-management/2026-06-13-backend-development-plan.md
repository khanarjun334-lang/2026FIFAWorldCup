# 后端开发任务计划

**日期**：2026-06-13
**对象**：后端工程师、测试、技术负责人、项目负责人
**当前基线**：2026-06-13 使用 Java 21 执行 `$env:JAVA_HOME='D:\Java\JDK21'; $env:Path="$env:JAVA_HOME\bin;$env:Path"; mvn -f backend\pom.xml test`，99 个测试全部通过。

## 1. 当前后端状态

已实现模块：

- `auth`
- `dictionary`
- `audit`
- `source`
- `sync`
- `fact`
- `evidence`
- `review`
- `approval`
- `publication`
- `publicapi`
- `rule`
- `common`

已存在的公开接口：

- `/api/public/dictionaries`
- `/api/public/snapshots`
- `/api/public/snapshots/{entityType}/{entityId}`
- `/api/public/snapshots/{entityType}/{entityId}/facts`
- `/api/public/players/{playerId}`

已存在的后台/内部能力：

- 认证、角色、权限、用户。
- 来源、规则、事实、证据、审核任务、审批、发布、审计日志、同步任务。

当前差距：

- 类型化公开页面 API 不完整。
- 赛事、球队、球员、比赛的后台实体管理 API 需要补齐。
- OpenAPI 需要根据控制器同步。
- 接口级 RBAC 和 `/api/internal/**` 签名校验是上线前阻断项。
- 发布快照模型当前按 `publication_batch_id + entity_type + entity_id` 唯一，不能承载同一批次内同一实体的多个 fact，是公开发布链路阻断项。
- `/api/public/snapshots/{entityType}/{entityId}` 当前只返回一条 current snapshot，语义不能代表完整实体快照。

## 2. 后端执行原则

- 保持模块化单体，不引入 Spring Cloud、Kafka、RabbitMQ、Elasticsearch。
- 沿用 MyBatis Mapper 和 XML 风格。
- 业务规则先补 Service 测试，再补 Controller 测试。
- 所有后台/内部写接口必须明确认证、权限或签名、幂等、审计。
- 前端可见响应结构必须稳定，并写入 API 契约。

## 3. 后端工作流分工

| 工作流 | 负责角色 | 目标 |
| --- | --- | --- |
| BE-S | 安全治理工程师 | 关闭认证、RBAC、内部签名、默认管理员、审计风险。 |
| BE-C | API 契约工程师 | 同步 OpenAPI，冻结 route-to-api 矩阵。 |
| BE-P | 公开 API 工程师 | 补齐 v1.0 前台页面所需类型化读接口。 |
| BE-PUB | 发布模型工程师 | 修正发布快照多 fact 模型和公开快照语义。 |
| BE-E | 实体管理工程师 | 补齐赛事、球队、球员、比赛管理接口。 |
| BE-Q | 质量工程师 | 补齐 Flyway/MySQL 验证、契约测试和端到端链路。 |

## 4. 任务拆解

### BE-S01：保护 `/api/internal/**`

**优先级**：P0
**依赖**：无
**交付物**：内部请求签名校验和防重放。

验收标准：

- `/api/internal/**` 缺少或伪造 `X-Signature`、`X-Timestamp`、`X-Nonce` 时拒绝访问。
- 时间戳偏移有明确上限。
- nonce 在防重放窗口内重复使用会被拒绝。
- 测试覆盖缺失签名、错误签名、过期时间戳、重复 nonce、合法签名。
- 同步任务 run/report/retry/dead-letter replay 的正常路径继续通过测试。

### BE-S02：接口级权限校验

**优先级**：P0
**依赖**：现有 auth 模块
**交付物**：后台接口权限映射和 forbidden 测试。

验收标准：

- 每个 `/api/admin/**` 端点映射到具体权限码或明确的登录态规则。
- 超级管理员保留全量访问。
- 至少一个低权限角色在写入、发布、回滚、规则、来源变更接口上被拒绝。
- forbidden 响应使用统一错误结构。
- 权限矩阵写入 OpenAPI 或后端权限文档。

### BE-S03：默认管理员启动策略

**优先级**：P0
**依赖**：`V4__admin_auth_schema.sql`
**交付物**：本地、staging、生产环境的默认管理员策略。

验收标准：

- 本地环境可以保留默认管理员以便开发。
- staging 和生产必须要求修改、覆盖或禁用固定默认密码。
- 部署检查表明确默认管理员的创建、轮换和禁用步骤。

### BE-C01：同步 OpenAPI

**优先级**：P0
**依赖**：当前控制器清单
**交付物**：`docs/openapi/openapi-v1.yaml` 与当前控制器和 v1.0 计划一致。

验收标准：

- OpenAPI 覆盖 public snapshot、public player、dictionary、auth、source、sync、fact、evidence、review、approval、publication、rule、audit、roles、permissions、users。
- 未实现接口要删除、标记计划中，或移到 v1.1。
- public、admin、internal 的认证要求准确。
- 前端负责人确认可基于该文档生成或手写客户端。

### BE-C02：冻结 route-to-api 矩阵

**优先级**：P0
**依赖**：BE-C01 初稿
**交付物**：每个 v1.0 前端路由到后端 API 的映射表。

验收标准：

- 前台路由映射到类型化公开 API。
- 后台路由映射到后台 API 和权限码。
- 缺失接口明确对应后端任务。
- v1.1 路由明确排除在 v1.0 验收外。

### BE-PUB01：修正发布批次多 fact 模型

**优先级**：P0
**依赖**：现有 publication 表和服务
**交付物**：同一发布批次可以发布同一实体的多个 fact。

验收标准：

- `publication_snapshots` 显式持有 `fact_key`，或采用等价的可索引字段表达 fact 维度。
- 唯一约束不再是 `publication_batch_id + entity_type + entity_id`，而是包含 fact 维度。
- `PublicationService.publish` 不再按 batch+entity 拦截不同 factKey 的事实。
- 同一 batch 内同一 entity 的 `name`、`country`、`market_value` 等不同 factKey 可以分别生成 snapshot 和 record。
- 同一 batch 内同一 entity 同一 factKey 的重复发布仍然被拦截。
- 回滚和 `is_current` 切换按 entity+factKey 生效，不错误清除同一实体的其他 current fact。
- 新增迁移脚本、Mapper、Service 测试和 Controller 测试覆盖上述行为。

### BE-PUB02：稳定公开快照详情接口语义

**优先级**：P0
**依赖**：BE-PUB01
**交付物**：避免单实体详情接口被误解为完整实体快照。

验收标准：

- 在 OpenAPI 和 route-to-api 矩阵中明确 `/api/public/snapshots/{entityType}/{entityId}/facts` 是当前事实列表接口。
- `/api/public/snapshots/{entityType}/{entityId}` 二选一处理：
  - 改为聚合实体快照响应，返回该实体所有 current fact snapshots，并按 factKey 组织。
  - 或标记为 deprecated，改名/新增明确的 latest-fact 接口，前端禁止使用它构建实体详情页。
- 测试覆盖同一实体存在多条 current fact snapshot 时的返回语义。
- 前端公开页只使用类型化公开 API 或 `/facts` 列表，不使用 `LIMIT 1` 的单条快照结果拼实体页。

### BE-P01：公开赛事 API

**优先级**：P1
**依赖**：BE-C02、BE-PUB02
**交付物**：赛事列表、详情、赛事赛程接口。

验收标准：

- `GET /api/public/competitions`
- `GET /api/public/competitions/{competitionId}`
- `GET /api/public/competitions/{competitionId}/matches`
- 响应只读取发布态数据。
- 测试证明草稿、待审、冲突数据不会暴露。

### BE-P02：公开球队 API

**优先级**：P1
**依赖**：BE-P01 或现有发布快照
**交付物**：球队详情、阵容、球队赛程接口。

验收标准：

- `GET /api/public/teams/{teamId}`
- `GET /api/public/teams/{teamId}/squad`
- `GET /api/public/teams/{teamId}/schedule`
- 支撑 v1.0 球队详情页。
- 缺失阵容或投影数据时返回结构化空态，不返回 500。

### BE-P03：公开比赛和搜索 API

**优先级**：P1
**依赖**：BE-P01
**交付物**：比赛详情和公开搜索。

验收标准：

- `GET /api/public/matches/{matchId}`
- `GET /api/public/search?q=&types=`
- 搜索只返回发布态实体。
- 搜索有最小关键词长度和稳定响应结构。

### BE-P04：公开球员 API 补齐

**优先级**：P1
**依赖**：现有公开球员详情接口
**交付物**：球员页完整 API 覆盖。

验收标准：

- 现有 `GET /api/public/players/{playerId}` 保持兼容。
- 补齐或同步球员画像、证据摘要接口。
- 响应覆盖当前俱乐部、身价、伤停、角色标签、能力指标、证据摘要。
- 缺失画像或证据时返回明确空态。

### BE-E01：后台实体管理 API

**优先级**：P1
**依赖**：BE-S02
**交付物**：赛事、球队、球员、比赛的后台管理接口。

验收标准：

- 后台可列表查询和查看赛事、球队、球员、比赛。
- 后台可创建和更新 v1.0 UI 需要的实体字段。
- 写接口有权限校验和审计日志。
- Service 测试覆盖校验规则和状态流转。

### BE-E02：公开投影完整性检查

**优先级**：P1
**依赖**：现有投影表
**交付物**：公开投影表完整性检查。

验收标准：

- 检查球员当前俱乐部、身价、球队阵容、比赛赛程投影。
- 无效引用输出实体 ID、字段和来源批次。
- 检查可在测试和 staging 运行，不修改生产数据。

### BE-Q01：Flyway 迁移验证

**优先级**：P0
**依赖**：现有 Flyway 脚本
**交付物**：MySQL 兼容环境的迁移验证命令或 CI 任务。

验收标准：

- 能在 MySQL 8 兼容运行时执行全部迁移。
- 验证不只依赖 H2 的 `foundation-test-schema.sql`。
- 失败信息能定位迁移文件和 SQL。

### BE-Q02：端到端治理链路测试

**优先级**：P1
**依赖**：BE-S01、BE-S02、BE-P 系列任务
**交付物**：fact -> evidence -> review -> publication -> public read 自动化验证。

验收标准：

- 创建一条 fact。
- 绑定 evidence。
- 审核通过。
- 生成 publication snapshot。
- 公开 API 只读取发布快照。
- 回滚能恢复上一版发布态。

## 5. 后端里程碑

| 里程碑 | 后端目标 | 退出门槛 |
| --- | --- | --- |
| M0 安全/契约冻结 | BE-S01、BE-S02、BE-S03、BE-C01、BE-C02、BE-PUB01、BE-PUB02 | 内部安全、发布快照模型和 route-to-api 未冻结前，前端不得开始真实联调。 |
| M1 公开读 API | BE-P01、BE-P02、BE-P03、BE-P04 | 前台页面可使用类型化 API 响应。 |
| M2 后台实体 API | BE-E01、BE-E02 | 后台可管理核心实体和投影。 |
| M3 质量加固 | BE-Q01、BE-Q02 | 迁移和治理链路可验证。 |
| M4 staging 候选 | 缺陷修复 | 测试通过、OpenAPI 同步、安全清单完成。 |

## 6. 后端完成定义

后端任务完成必须满足：

- Service 和 Controller 测试覆盖新增行为。
- 使用 Java 21 执行 `$env:JAVA_HOME='D:\Java\JDK21'; $env:Path="$env:JAVA_HOME\bin;$env:Path"; mvn -f backend\pom.xml test` 通过。
- 接口变化同步到 OpenAPI 或 API 契约。
- 写接口明确权限、审计、幂等、trace 行为。
- 前端可见响应结构经前端负责人确认。
- 不把 v1.1 接口作为 v1.0 承诺暴露。
