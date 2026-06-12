# 赛事数据库平台：后端技术架构说明

**版本**：v1.1（收敛版）  
**依赖文档**：
- `2026-06-11-sports-database-platform-prd.md`
- `2026-06-11-sports-database-platform-prd-appendix.md`
- `2026-06-11-sports-database-platform-page-prototype.md`
- `2026-06-11-sports-database-platform-database-schema.md`
- `2026-06-11-sports-database-platform-api-spec.md`
- `2026-06-11-sports-database-platform-development-task-breakdown.md`
- `2026-06-11-sports-database-platform-v1-1-converged-plan.md`

**用途**：定义后端的实际工程组织方式、领域边界、模块化单体优先策略和未来拆分路径。

---

## 1. 架构目标

1. 支持赛事通用化，不绑定单一赛事。
2. 支持采集、审核、发布、分析四类核心能力。
3. 支持前后端分离与服务解耦。
4. 支持后续扩展到欧冠、亚洲杯、女足世界杯等不同赛事。
5. 支持高可维护性与可观测性。

---

## 2. 首期冻结技术选型

### 2.1 后端语言与框架
- **Java 21**
- **Spring Boot 3.x** 作为基础框架
- **Maven** 作为后端构建工具
- **Spring Cloud** 作为未来拆分与治理预留，而非首期强制微服务化

### 2.2 数据层
- 关系型数据库：**MySQL 8.0** 作为 v1.0 默认落地数据库
- 数据库迁移：**Flyway**
- 缓存：**Redis 7**，用于公共读接口缓存、热点发布快照和限流计数
- 搜索：可预留 Elasticsearch 接口用于全文检索与来源搜索
- 对象存储：S3 兼容对象存储；开发与私有化环境优先 MinIO，用于图片、快照、海报、证据附件

### 2.3 消息与任务
- v1.0 先采用 **Spring Scheduler + `sync_jobs` 表** 承载定时采集、重试、死信与人工补偿
- RabbitMQ / Kafka 作为后续增强，不进入 v1.0 强依赖

### 2.4 API 与文档
- RESTful API
- Swagger / OpenAPI

### 2.5 鉴权
- 后台与内部接口默认采用 **JWT Bearer Token + RBAC**
- 内部任务接口额外要求 `X-Signature`、`X-Timestamp`、`X-Nonce`
- 如未来改为 Cookie / Session 模式，必须补充 CSRF 防护策略

### 2.6 前端工程
- 前端框架：**React 18 + TypeScript + Vite**
- 路由：React Router
- 状态管理：Zustand
- 样式：Tailwind CSS + CSS Modules，用于页面级定制
- 图表与可视化：ECharts 或 Recharts；球场阵型组件优先自研 SVG/Canvas 组件

---

## 3. 实际工程组织方式

### 3.1 首期不以微服务作为实现主体
v1.0 与 v1.1 首先采用 **Spring Boot 模块化单体**，按领域包边界隔离，避免一开始引入过高的部署与运维成本。

### 3.2 建议的领域包
- `competition`
- `team`
- `player`
- `match`
- `evidence`
- `review`
- `publish`
- `sync`
- `analysis`
- `source`
- `auth`
- `common`

### 3.3 各包的职责

#### `competition`
- 赛事管理
- 阶段配置
- 赛事状态维护

#### `team`
- 球队基础信息
- 阵容管理
- 首发/替补关联

#### `player`
- 球员档案
- 能力画像
- 荣誉与履历

#### `match`
- 比赛管理
- 赛程管理
- 比分与关键事件

#### `evidence`
- 事实创建与维护
- 证据绑定
- 来源关联
- 冲突检测

#### `review`
- 待审队列
- 审核动作
- 审核日志
- 补证与驳回

#### `publish`
- 发布记录
- 发布快照
- 回滚切换

#### `sync`
- 外部抓取
- 数据归一化
- 幂等与补偿

#### `analysis`
- 球员画像计算
- 对比报告生成
- 替补影响力分析（v1.1）

#### `source`
- 来源配置
- 规则配置
- 位置模板

#### `auth`
- 登录认证
- RBAC
- Token 管理

#### `common`
- 公共工具
- 通用响应
- 异常与审计

---

## 4. 未来拆分预留
如果后续业务量和团队规模上升，可从模块化单体中按需拆出：
- `gateway-service`
- `auth-service`
- `competition-service`
- `team-service`
- `player-service`
- `match-service`
- `evidence-service`
- `review-service`
- `publish-service`
- `analysis-service`
- `source-service`
- `sync-service`

但这不是首期实现主体。

---

## 5. 服务调用关系

### 5.1 主链路
1. `sync` 模块抓取外部数据
2. 写入 `evidence` 模块
3. 生成候选事实
4. `review` 模块创建审核任务
5. 审核通过后进入 `publish` 模块
6. `analysis` 模块生成分析结果（v1.1）
7. 网关或前台后端接口提供发布数据

### 5.2 典型调用
- `player` 模块提供球员基础数据给 `analysis`
- `team` 模块提供阵容给 `analysis`
- `evidence` 模块提供事实证据给 `review`
- `publish` 模块提供发布态数据给前台

---

## 6. 数据归属建议

### 6.1 单模块主责原则
每个实体应由唯一领域模块主责：
- `Competition` -> `competition`
- `Team` -> `team`
- `Player` -> `player`
- `Match/Schedule` -> `match`
- `Fact/Evidence` -> `evidence`
- `ReviewTask` -> `review`
- `PublicationRecord` -> `publish`
- `ComparisonReport` -> `analysis`

### 6.2 避免跨模块直接写表
模块之间通过服务层调用、事件或任务协调，不建议多个模块直接操作同一表。

---

## 7. 事件与异步建议

### 7.1 适合异步的场景
- 数据采集完成后触发事实生成
- 事实更新后触发审核任务创建
- 审核通过后触发发布生成
- 球员资料变更后触发画像重算
- 球队阵容变化后触发对比报告更新（v1.1）

### 7.2 事件名称建议
- `fact.created`
- `fact.updated`
- `review.approved`
- `review.rejected`
- `publication.created`
- `player.profile.rebuilt`
- `comparison.generated`

---

## 8. 接口层与模块层映射

### 8.1 前台接口
由应用网关或 API 层路由到：
- `competition`
- `team`
- `player`
- `match`
- `publish`
- `analysis`（仅 v1.1）

### 8.2 后台接口
由应用网关或 API 层路由到：
- `competition`
- `team`
- `player`
- `evidence`
- `review`
- `publish`
- `source`
- `sync`
- `analysis`（仅 v1.1）

---

## 9. 拆分演进建议

### 第一阶段
先不强行全量微服务化，采用模块化单体实现。

### 第二阶段
当满足拆分触发条件后，再优先拆出：
1. `gateway-service`
2. `auth-service`
3. `competition-service`
4. `player-service`
5. `team-service`

### 第三阶段
再拆出：
- `evidence-service`
- `review-service`
- `publish-service`
- `analysis-service`
- `source-service`
- `sync-service`

### 说明
这样能降低首期复杂度，同时保留未来扩展能力。

---

## 9. 可观测性建议

1. 每个服务必须带统一 `traceId`。
2. 所有审核和发布行为必须入审计日志。
3. 采集任务必须记录成功/失败/重试次数。
4. 对比报告生成过程建议记录耗时与输入快照。

---

## 10. 错误处理建议

### 10.1 错误分层
- 参数错误
- 权限错误
- 业务冲突错误
- 采集失败错误
- 审核冲突错误
- 发布失败错误

### 10.2 错误响应统一化
前后端统一错误码，避免每个服务各自定义风格。

---

## 11. 配置建议

### 11.1 环境配置
- dev
- test
- staging
- prod

### 11.2 配置中心
后续可引入 Spring Cloud Config 或其他配置中心管理：
- 来源配置
- 权重配置
- 审核规则
- 发布策略

---

## 12. 总结

后端建议采用“先模块化、后微服务拆分”的方式。

首期的重点不是服务数量，而是：
- 数据模型稳定
- 采集链路清晰
- 审核发布链路清晰
- 前台只读发布态数据
- 能平滑扩展到其他赛事

这套拆分方式既满足 Java + Spring Cloud 的技术方向，也不会让首版实现成本过高。
