# 项目文档索引

本目录存放 2026 FIFA World Cup 数据平台的产品、工程、接口、UI 和审计文档。

## 当前权威文档

| 领域 | 主文档 | 说明 |
| --- | --- | --- |
| 产品范围 | `superpowers/specs/2026-06-11-sports-database-platform-prd.md` | 产品目标和平台范围。 |
| v1.0 开发准入 | `superpowers/specs/2026-06-12-sports-database-platform-development-readiness.md` | 范围冻结、v1.0 / v1.1 边界。 |
| 技术架构 | `superpowers/specs/2026-06-11-sports-database-platform-tech-architecture.md` | 高层技术架构。 |
| 后端执行计划 | `superpowers/plans/` | 按后端服务域拆分的执行计划。 |
| 项目管理 | `project-management/README.md` | 当前上线总排期、交付监工、架构冻结和前后端执行计划。 |
| 路由/API 矩阵 | `project-management/route-to-api-matrix.md` | v1.0 前端路由、后端 API、OpenAPI 和后台 RBAC 权限冻结关系。 |
| UI 交付 | `ui-design/README.md` | 正式 UI 设计交付和落地说明。 |
| UI 资产 | `ui-concepts/README.md` | 推荐概念图和历史参考图说明。 |
| API 草案 | `openapi/openapi-v1.yaml` | 当前草案已收敛到已实现 Controller 子集，后续接口实现后再扩展。 |
| 最新审计 | `project-audit-2026-06-16.md` | 当前文档管理和代码审查结论。 |

## 维护规则

- 根目录 `README.md` 只维护项目状态、本地启动和关键入口。
- 本文件作为文档地图；新增重要文档成为权威来源时，需要在这里补充。
- Controller 路径、请求参数、响应结构或认证规则变化时，必须同步更新 API 文档。
- 产品和 UI 文档必须明确标注 v1.0 与 v1.1 范围，避免验收口径混淆。
- 生成稿或探索稿 UI 图片默认只作为参考，除非 `ui-design/README.md` 明确标记为当前推荐稿。

## 当前文档健康状态

- 根 README 的本地 Java 21、Maven、Node.js、npm 命令入口已更新。
- UI 设计文档是 UTF-8 中文 Markdown，按 UTF-8 读取时内容正常。
- OpenAPI 已由后端合约测试约束为当前已实现 Controller 子集；用于客户端生成前仍需补齐认证、错误码和权限矩阵。
- Route-to-API 矩阵已冻结当前前端路由、后端 API、RBAC 权限和联调缺口；新增页面或接口时必须同步更新。
- 前端实现仍是路由壳；UI 交付文档领先于当前运行中的前端页面。
