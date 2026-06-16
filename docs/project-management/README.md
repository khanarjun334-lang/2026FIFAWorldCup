# 项目管理文档索引

本目录用于承接当前项目的架构冻结、前后端任务下发、进度监工和验收控制。文档只约束开发计划与交付标准，不直接修改业务代码。

## 文档清单

| 文档 | 用途 |
| --- | --- |
| `2026-06-15-full-delivery-schedule.md` | 从当前开发基线到生产上线的全量日期排期、任务拆解、验收门槛和回滚预案。 |
| `2026-06-13-architecture-selection.md` | 基于当前仓库状态冻结 v1.0 架构选型与边界。 |
| `2026-06-13-backend-development-plan.md` | 下发后端工作流、任务顺序、依赖关系和验收门槛。 |
| `2026-06-13-frontend-development-plan.md` | 下发前端工作流、页面/API 优先级和验收门槛。 |
| `2026-06-13-delivery-supervision-plan.md` | 定义里程碑、日报周会、风险升级、缺陷分级和发布准入。 |
| `default-admin-policy.md` | BE-S03 默认管理员在 local/dev/test 与 staging/production 的启用、禁用和启动校验策略。 |
| `route-to-api-matrix.md` | BE-C02 前端路由、后端 API、OpenAPI 和后台 RBAC 权限冻结矩阵。 |

## 使用顺序

管理 v1.0 开发时，按以下顺序解释文档：

1. `2026-06-15-full-delivery-schedule.md`
2. `route-to-api-matrix.md`
3. `2026-06-13-architecture-selection.md`
4. `2026-06-13-delivery-supervision-plan.md`
5. `2026-06-13-backend-development-plan.md`
6. `2026-06-13-frontend-development-plan.md`
7. 既有产品、API、UI 与后端实现计划：`docs/superpowers/`、`docs/openapi/`、`docs/ui-design/`

## 当前上线目标

| 发布 | 日期 | 目标 |
| --- | --- | --- |
| R0 开发基线冻结 | 2026-06-19 | 安全、发布模型、API 契约和 route-to-api 冻结。 |
| R1 公开读 MVP 预发 | 2026-07-03 | 首页、赛事、球队、球员、赛程读取发布态数据。 |
| R2 后台治理 Beta 预发 | 2026-07-17 | 采集、审核、证据、来源、规则、发布、审计联通。 |
| R3 v1.0 staging 候选 | 2026-07-31 | 端到端治理链路、迁移验证、回归和性能检查完成。 |
| R4 v1.0 生产上线 | 2026-08-07 | 生产发布、监控、回滚预案和上线观察启动。 |
| R5 上线后复盘 | 2026-08-14 | 缺陷复盘、稳定性报告、v1.1 入口评审。 |

## 当前基线

2026-06-16 已验证：

- 后端：使用 Java 21 执行 `$env:JAVA_HOME='D:\Java\JDK21'; $env:Path="$env:JAVA_HOME\bin;$env:Path"; mvn -f backend\pom.xml test`，通过 133 个测试。
- 前端：在 `frontend/` 执行 `npm run build` 通过；`npm run test:run` 通过 66 个测试。
- 内部同步接口已加入 Bearer token、HMAC 签名、query/body 签名覆盖和 nonce 防重放测试。
- 后台 `/api/admin/**` 已加入端点级 RBAC，未匹配后台端点默认拒绝。
- 发布快照模型已加入 `factKey` 维度，公开实体快照接口已改为按 factKey 聚合。
- 默认管理员策略已加入启动期检查；staging/production 不能带固定默认 `admin` 密码启动。
- OpenAPI 草案已收敛到当前已实现 Controller，并由 `OpenApiContractTests` 防止文档声明未实现路径。
- Route-to-API 冻结矩阵已记录当前前端路由、后端 API、RBAC 权限和未实现缺口。
- 公开赛事 API 已改为从当前发布快照聚合读取，不再直读 `competitions` 表作为公开态。
- Flyway/MySQL 8 迁移已有 Testcontainers 集成测试入口：`mvn -f backend\pom.xml -Pmysql-migration-test verify`；本机 Testcontainers 受 Docker Desktop npipe 代理影响未能识别 daemon，但已用隔离 MySQL 8.0.36 + Flyway 10 容器手动验证 V1 -> V13 迁移通过。
- 前端仍是路由壳，下一阶段重点是真实 API 联调和页面落地。
