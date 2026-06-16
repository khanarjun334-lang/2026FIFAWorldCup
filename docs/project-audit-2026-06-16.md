# 项目审计 - 2026-06-16

范围：审查当前未提交代码、文档和最近提交基线；本轮只维护文档并提出审计结论，不修改业务代码。

## 总结

本轮未发现需要阻断提交的代码问题。上一轮关注的公开赛事数据源问题已修复：`PublicCompetitionService` 现在从 `publication_snapshots` 的当前发布快照按 `factKey` 聚合读取，不再直接把 `competitions.status = ACTIVE` 当作公开发布态。

可以提交的范围包括：后端安全与发布快照改造、公开赛事 API、OpenAPI/route-to-api 文档、默认管理员策略文档、前端路由壳和测试基线。MySQL 8 全量迁移已通过隔离 Docker 手动验证：新建本项目专用 MySQL 8.0.36 容器和一次性 Flyway 10 容器，成功执行 V1 -> V13。`mysql-migration-test` 的 Testcontainers 入口在本机仍受 Docker Desktop npipe 代理影响，未能自动识别 Docker daemon。

## 验证记录

| 检查项 | 命令 | 结果 |
| --- | --- | --- |
| 当前分支 | `git status --short --branch` | `codex/be-p01-public-competition-matches`，存在本轮未提交变更 |
| Diff 空白检查 | `git diff --check` | 通过 |
| 后端测试 | `$env:JAVA_HOME='D:\Java\JDK21'; $env:Path="$env:JAVA_HOME\bin;$env:Path"; mvn -f backend\pom.xml test` | 通过，133 tests，0 failures |
| 前端构建 | `npm run build` in `frontend/` | 通过 |
| 前端测试 | `npm run test:run` in `frontend/` | 通过，5 files / 66 tests |
| OpenAPI 合约 | 后端测试内 `OpenApiContractTests` | 通过，文档路径为当前 Controller 映射子集 |
| MySQL 8 迁移 | 隔离 Docker：MySQL 8.0.36 + `flyway/flyway:10-alpine`，挂载 `backend/src/main/resources/db/migration` | 通过，13 migrations applied，当前版本 v13 |
| Testcontainers 入口 | `mvn -f backend\pom.xml -Pmysql-migration-test verify` | 环境失败：Docker Desktop npipe 代理返回 400，Testcontainers 未识别 daemon |

## 审计结论

### A1 - 通过 - 公开赛事 API 已回到发布快照链路

证据：
- `backend/src/main/java/com/worldcup/dataplatform/publicapi/service/PublicCompetitionService.java` 使用 `selectCurrentListByEntityType("COMPETITION")` 与 `selectCurrentListByEntity("COMPETITION", id)` 聚合已发布快照。
- `backend/src/test/java/com/worldcup/dataplatform/publicapi/PublicCompetitionServiceTests.java` 覆盖“未发布但 ACTIVE 的赛事不可见”和“发布快照可见”。
- `docs/project-management/route-to-api-matrix.md` 已声明公开赛事列表和详情必须来自发布快照。

结论：上一轮 High 风险已关闭。

### A2 - 通过 - 后台 RBAC 和内部接口认证边界清晰

证据：
- `/api/admin/**` 由 `AdminAuthorizationFilter` 做端点级权限检查，未匹配后台端点默认 403。
- `/api/internal/**` 由 Bearer token、HMAC canonical request、timestamp 和 nonce 保护。
- `AdminAuthorizationControllerTests` 与 `SyncJobControllerTests` 覆盖低权限拒绝、未映射拒绝、签名篡改和 nonce 重放。

残余风险：`InternalNonceStore` 当前为单 JVM 内存存储，多实例生产部署需替换为 Redis 或数据库共享存储。

### A3 - 通过 - 发布快照模型支持同实体多 fact

证据：
- V13 为 `publication_snapshots` 增加 `fact_key`，并将唯一键调整为 `(publication_batch_id, entity_type, entity_id, fact_key)`。
- `PublicationServiceTests` 覆盖同实体多 fact、同批次多 fact、同 factKey 替换和回滚。
- `PublicSnapshotService` 隐藏公开响应里的 `sourceFactId`，详情按 `facts` map 聚合。

注意：MySQL 8 迁移脚本本身已通过独立容器验证；后续仍需修复或规避 Windows Docker Desktop npipe 代理导致的 Testcontainers 自动发现问题。

### A4 - 通过 - 前端测试基线已恢复

证据：
- `npm run build` 通过。
- `npm run test:run` 通过，66 tests。
- `frontend/src/api/client.ts`、`frontend/src/api/auth.ts`、`frontend/src/stores/sessionStore.ts` 和 UI 基础组件均有对应测试。

结论：上一轮前端红测和 EOF 空白问题已关闭。

## 后续审计关注

1. 在 CI 或 Linux Docker 环境补跑 `mvn -f backend\pom.xml -Pmysql-migration-test verify`，确认 Testcontainers 自动化入口可用；本机已用隔离 Docker 容器确认 V1 -> V13 真实 MySQL 迁移。
2. 多实例部署前将 `InternalNonceStore` 切换为共享 nonce 存储。
3. 新增 Controller 时同步更新 `docs/openapi/openapi-v1.yaml`、`docs/project-management/route-to-api-matrix.md` 和 RBAC 测试。
4. 前端下一阶段接入真实 API 时，优先从 route-to-api 矩阵标记为 `Ready` 的页面开始。

## 提交建议

本轮可提交为一个审计通过的集成提交。提交信息建议：`feat: add audited public competition and admin security baseline`。
