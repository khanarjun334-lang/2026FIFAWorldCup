# 赛事数据库平台：开发就绪冻结清单

**版本**：v1.0 开发准入版  
**日期**：2026-06-12  
**用途**：作为进入正式开发前的单页准入标准，冻结技术栈、文档权威顺序、v1.0 范围和工程化前置条件。

---

## 1. 当前结论

当前设计文档已经可以支撑 **v1.0 工程初始化与核心闭环开发**，但不应直接把所有页面和分析能力并行开工。

允许立即启动：
- Git 仓库初始化
- 后端 Spring Boot 模块化单体骨架
- 前端 React 工程骨架
- MySQL 8.0 + Flyway 基线迁移
- OpenAPI 契约生成
- v1.0 核心链路开发：采集 -> 证据 -> 审核 -> 发布快照 -> 前台只读展示

暂不进入 v1.0 正式开发：
- 双队对比页
- 位置 PK 页
- 替补分析页
- 自动生成复杂战术对位报告
- Elasticsearch 全文检索
- RabbitMQ / Kafka 任务总线
- Spring Cloud 微服务拆分

---

## 2. 文档权威顺序

若文档之间出现冲突，以以下顺序为准：

1. 本文档
2. `2026-06-11-sports-database-platform-prd.md`
3. `2026-06-11-sports-database-platform-tech-architecture.md`
4. `2026-06-11-sports-database-platform-ddl.sql.md`
5. `2026-06-11-sports-database-platform-api-contracts.md`
6. `2026-06-12-sports-database-platform-complete-ui-design.md`
7. 其他补充设计文档

旧版 `page-prototype` 与 `frontend-architecture` 中出现的 v1.1 页面，仅作为后续设计参考，不构成 v1.0 交付承诺。

---

## 3. 冻结技术栈

### 后端
- Java 21
- Spring Boot 3.x
- Maven
- 模块化单体
- Spring Scheduler + `sync_jobs` 表承载 v1.0 采集任务
- Swagger / OpenAPI 输出接口文档

### 数据与基础设施
- MySQL 8.0
- Flyway
- Redis 7
- MinIO 或 S3 兼容对象存储
- 本地、测试、生产三套环境配置

### 前端
- React 18
- TypeScript
- Vite
- React Router
- Zustand
- Tailwind CSS + CSS Modules
- ECharts 或 Recharts

### 安全
- JWT Bearer Token
- RBAC
- 内部接口签名：`X-Signature`、`X-Timestamp`、`X-Nonce`
- 后台写接口记录审计日志
- 发布、回滚、规则变更走 maker-checker 或二次确认

---

## 4. v1.0 必做范围

### 后台能力
- 赛事、球队、球员、赛程基础管理
- 来源管理
- 采集任务触发、状态上报、失败重试、死信、人工补偿
- 事实入库
- 证据绑定
- 冲突识别
- 审核队列
- 审核通过、驳回、要求补证
- 发布批次生成
- 发布快照生成
- 发布回滚
- 审计日志
- SLA / SLO 监控指标

### 前台能力
- 首页
- 赛事详情页
- 球队详情页
- 球员详情页
- 赛程页
- 已发布事实的证据摘要
- 前台只读发布态数据

### 数据能力
- 结构化 Fact
- Evidence
- ReviewTask
- PublicationRecord
- PublicationSnapshot
- SyncJob
- AuditLog
- Approval
- 基础 PlayerProfile

---

## 5. 开发前必须完成的工程动作

1. 初始化 Git 仓库。
2. 建立 `main`、`develop`、功能分支策略。
3. 创建后端工程骨架。
4. 创建前端工程骨架。
5. 将 `ddl.sql.md` 拆分为正式 Flyway 迁移脚本。
6. 初始化状态字典、角色、权限、来源类型、赛事样例数据。
7. 从 `api-contracts.md` 生成 OpenAPI 初稿。
8. 建立后端单元测试、集成测试、接口契约测试目录。
9. 建立前端路由、布局、API Client、状态管理基础结构。
10. 建立本地开发环境配置示例，不提交真实密钥。

---

## 6. 数据库落地规则

- `ddl.sql.md` 是 v1.0 数据库结构来源。
- 正式执行必须使用 Flyway，不直接手工执行 Markdown 中的 SQL 片段。
- `publication_snapshots` 是发布态读取与回滚的核心表。
- `sync_jobs.idempotency_key` 必须唯一。
- 同一 `publication_batch_id + entity_type + entity_id` 只能生成一份发布快照。
- 状态字段必须由后端枚举和初始化字典共同约束。
- JSON 字段必须在应用层做 Schema 校验。
- 所有发布、回滚、审批、规则变更必须写审计日志。

---

## 7. API 落地规则

- `api-contracts.md` 是联调权威契约。
- 所有响应使用统一结构。
- 后台与内部接口必须携带 `Authorization` 和 `X-Request-Id`。
- 审核、发布、回滚、同步、补偿、死信重放、规则启停必须携带 `Idempotency-Key`。
- 内部接口必须校验 `X-Signature`、`X-Timestamp`、`X-Nonce`。
- v1.0 不暴露双队对比、位置 PK、替补分析接口给前端。

---

## 8. 前端落地规则

- `complete-ui-design.md` 是 v1.0 前端页面与后台页面的主要依据。
- v1.0 只注册首页、赛事、球队、球员、赛程和后台核心工作台路由。
- v1.1 页面可以保留设计稿和组件预研，但不进入 v1.0 验收。
- 前台只读发布态接口，不读取待审、冲突中或草稿数据。
- 后台优先信息密度、表格可读性、状态清晰和固定操作区。

---

## 9. 验收准入

进入 v1.0 业务开发前，至少满足：

- 能在本地启动后端空工程。
- 能在本地启动前端空工程。
- Flyway 能创建空库基线表。
- OpenAPI 能生成接口文档页面。
- 后端能返回健康检查接口。
- 前端能调用健康检查接口。
- 本地环境不依赖真实生产密钥。
- Git 仓库存在且能提交基线代码。

---

## 10. 结论

项目可以进入 **v1.0 开发准备与骨架搭建阶段**。完成本文档第 5 节和第 9 节后，可以进入核心业务闭环开发。v1.1 分析页面和复杂对位能力继续保留设计，但不应影响 v1.0 排期。
