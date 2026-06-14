# 项目文档索引

本目录存放 2026 FIFA World Cup 数据平台的产品、工程、接口、UI 和审计文档。

## 当前权威文档

| 领域 | 主文档 | 说明 |
| --- | --- | --- |
| 产品范围 | `superpowers/specs/2026-06-11-sports-database-platform-prd.md` | 产品目标和平台范围。 |
| v1.0 开发准入 | `superpowers/specs/2026-06-12-sports-database-platform-development-readiness.md` | 范围冻结、v1.0 / v1.1 边界。 |
| 技术架构 | `superpowers/specs/2026-06-11-sports-database-platform-tech-architecture.md` | 高层技术架构。 |
| 后端执行计划 | `superpowers/plans/` | 按后端服务域拆分的执行计划。 |
| 项目管理 | `project-management/README.md` | 当前交付监工、架构冻结和前后端执行计划。 |
| UI 交付 | `ui-design/README.md` | 正式 UI 设计交付和落地说明。 |
| UI 资产 | `ui-concepts/README.md` | 推荐概念图和历史参考图说明。 |
| API 草案 | `openapi/openapi-v1.yaml` | 当前仅作草案；需要与已实现 Controller 重新对齐。 |
| 最新审计 | `project-audit-2026-06-13.md` | 当前文档管理和代码审查结论。 |

## 维护规则

- 根目录 `README.md` 只维护项目状态、本地启动和关键入口。
- 本文件作为文档地图；新增重要文档成为权威来源时，需要在这里补充。
- Controller 路径、请求参数、响应结构或认证规则变化时，必须同步更新 API 文档。
- 产品和 UI 文档必须明确标注 v1.0 与 v1.1 范围，避免验收口径混淆。
- 生成稿或探索稿 UI 图片默认只作为参考，除非 `ui-design/README.md` 明确标记为当前推荐稿。

## 当前文档健康状态

- 根 README 的本地 Java 21、Maven、Node.js、npm 命令入口已更新。
- UI 设计文档是 UTF-8 中文 Markdown，按 UTF-8 读取时内容正常。
- OpenAPI 与当前后端实现存在漂移，不能作为唯一接口契约或直接用于客户端生成。
- 前端实现仍是路由壳；UI 交付文档领先于当前运行中的前端页面。
