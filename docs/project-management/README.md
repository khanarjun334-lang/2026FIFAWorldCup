# 项目管理文档索引

本目录用于承接当前项目的架构冻结、前后端任务下发、进度监工和验收控制。文档只约束开发计划与交付标准，不直接修改业务代码。

## 文档清单

| 文档 | 用途 |
| --- | --- |
| `2026-06-13-architecture-selection.md` | 基于当前仓库状态冻结 v1.0 架构选型与边界。 |
| `2026-06-13-backend-development-plan.md` | 下发后端工作流、任务顺序、依赖关系和验收门槛。 |
| `2026-06-13-frontend-development-plan.md` | 下发前端工作流、页面/API 优先级和验收门槛。 |
| `2026-06-13-delivery-supervision-plan.md` | 定义里程碑、日报周会、风险升级、缺陷分级和发布准入。 |

## 使用顺序

管理 v1.0 开发时，按以下顺序解释文档：

1. `2026-06-13-architecture-selection.md`
2. `2026-06-13-delivery-supervision-plan.md`
3. `2026-06-13-backend-development-plan.md`
4. `2026-06-13-frontend-development-plan.md`
5. 既有产品、API、UI 与后端实现计划：`docs/superpowers/`、`docs/openapi/`、`docs/ui-design/`

## 当前基线

2026-06-13 已验证：

- 后端：使用 Java 21 执行 `$env:JAVA_HOME='D:\Java\JDK21'; $env:Path="$env:JAVA_HOME\bin;$env:Path"; mvn -f backend\pom.xml test`，通过 99 个测试。
- 前端：在 `frontend/` 执行 `npm run build` 通过。
- 后端实现进度已超过早期 README 中的“骨架”描述。
- 前端仍是路由壳，下一阶段重点是真实 API 联调和页面落地。
- OpenAPI 与当前控制器存在漂移，未同步前不能用于生成客户端或对外交付。
- 发布快照模型存在 v1.0 阻断风险：当前同一批次同一实体不能发布多个 fact，必须在公开页真实联调前修正。
- 单实体公开快照详情接口当前只返回一条 current snapshot，前端不得把它当完整实体快照使用。
