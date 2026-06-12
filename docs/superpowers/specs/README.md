# 赛事数据库平台文档索引

本文档用于统一索引当前已创建的设计、架构、数据库、接口与执行文档，便于后续研发、测试、产品和运维查阅。

---

## 1. 总览

### 产品与范围
- `2026-06-11-sports-database-platform-prd.md`
- `2026-06-11-sports-database-platform-prd-appendix.md`
- `2026-06-11-sports-database-platform-v1-1-converged-plan.md`
- `2026-06-11-sports-database-platform-audit-revision.md`

### 页面与交互
- `2026-06-11-sports-database-platform-page-prototype.md`
- `2026-06-11-sports-database-platform-frontend-architecture.md`
- `2026-06-11-sports-database-platform-ui-visual-design.md`
- `2026-06-12-sports-database-platform-complete-ui-design.md`

### 数据与存储
- `2026-06-11-sports-database-platform-database-schema.md`
- `2026-06-11-sports-database-platform-publish-snapshot.md`
- `2026-06-11-sports-database-platform-fact-model.md`
- `2026-06-11-sports-database-platform-sync-jobs-design.md`
- `2026-06-11-sports-database-platform-ddl.sql.md`

### 接口与后端
- `2026-06-11-sports-database-platform-api-spec.md`
- `2026-06-11-sports-database-platform-api-contracts.md`
- `2026-06-11-sports-database-platform-tech-architecture.md`

### 安全、审计与运维
- `2026-06-11-sports-database-platform-security-observability.md`
- `2026-06-11-sports-database-platform-sla.md`
- `2026-06-11-sports-database-platform-approval-matrix.md`

### 执行与拆解
- `2026-06-11-sports-database-platform-development-task-breakdown.md`
- `2026-06-12-sports-database-platform-development-readiness.md`

---

## 2. 推荐阅读顺序

### 给产品/设计
1. `2026-06-11-sports-database-platform-prd.md`
2. `2026-06-12-sports-database-platform-complete-ui-design.md`
3. `2026-06-11-sports-database-platform-prd-appendix.md`
4. `2026-06-11-sports-database-platform-page-prototype.md`

### 给后端/架构
1. `2026-06-12-sports-database-platform-development-readiness.md`
2. `2026-06-11-sports-database-platform-tech-architecture.md`
3. `2026-06-11-sports-database-platform-ddl.sql.md`
4. `2026-06-11-sports-database-platform-database-schema.md`
5. `2026-06-11-sports-database-platform-api-contracts.md`

### 给前端
1. `2026-06-12-sports-database-platform-complete-ui-design.md`
2. `2026-06-11-sports-database-platform-frontend-architecture.md`
3. `2026-06-11-sports-database-platform-api-contracts.md`

### 给测试/运维
1. `2026-06-12-sports-database-platform-development-readiness.md`
2. `2026-06-11-sports-database-platform-security-observability.md`
3. `2026-06-11-sports-database-platform-sla.md`
4. `2026-06-11-sports-database-platform-approval-matrix.md`
5. `2026-06-11-sports-database-platform-api-contracts.md`
6. `2026-06-11-sports-database-platform-sync-jobs-design.md`

---

## 3. 文档状态说明

- `PRD`：已收敛到 `v1.0 / v1.1` 清晰边界
- `数据库设计`：包含发布快照、结构化事实、幂等同步、审计扩展
- `API 文档`：包含基础接口清单与实现级契约
- `技术架构`：以模块化单体为主，预留 Spring Cloud 拆分
- `任务拆解`：以 v1.0 核心闭环为主，v1.1 功能延后
- `UI 设计`：以 `2026-06-12-sports-database-platform-complete-ui-design.md` 和 `docs/ui-design/` 为准；早期视觉稿仅作风格参考

## 4. 文档权威顺序

若文档之间出现冲突，按以下顺序处理：

1. `2026-06-12-sports-database-platform-development-readiness.md`
2. `2026-06-11-sports-database-platform-prd.md`
3. `2026-06-11-sports-database-platform-tech-architecture.md`
4. `2026-06-11-sports-database-platform-ddl.sql.md`
5. `2026-06-11-sports-database-platform-api-contracts.md`
6. `2026-06-12-sports-database-platform-complete-ui-design.md`

旧版页面原型、前端骨架和 v0.1 视觉稿仅作为历史参考；其中双队对比、位置 PK、替补分析均以后续 v1.1 计划为准，不构成 v1.0 开发或验收承诺。

---

## 5. 说明

如后续新增文档，建议继续放在 `docs/superpowers/specs/` 下，并在本索引中补充链接。
