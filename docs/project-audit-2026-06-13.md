# 项目审计 - 2026-06-13

范围：仅做文档管理和代码审查，不修改业务代码。

## 总结

当前仓库进度已经超过旧版 README 描述的“工程骨架”阶段。后端已有覆盖 v1.0 数据治理闭环的服务实现和测试；前端仍是路由壳。最大的项目管理风险是文档漂移，尤其是 OpenAPI 与已实现 Controller 不一致。最大的代码审查风险是授权：认证已经存在，但没有发现端点级权限校验。

## 验证记录

| 检查项 | 命令 | 结果 |
| --- | --- | --- |
| 后端测试 | `$env:JAVA_HOME='D:\Java\JDK21'; $env:Path="$env:JAVA_HOME\bin;$env:Path"; mvn -f backend\pom.xml test` | 通过：99 个测试，0 失败 |
| 前端构建 | 在 `frontend/` 下执行 `npm run build` | 通过 |

环境说明：当前 shell 默认 Java 是 8，后端要求 Java 21。本机后端命令需要临时使用 `D:\Java\JDK21`。

## 文档问题

### D1 - 根 README 低估了当前实现进度

旧 README 仍描述后端和前端处于业务开发前的 skeleton 阶段。当前后端已经包含认证、来源、同步、事实、证据、审核、审批、发布、审计和公开 API 等模块。README 已更新为当前真实状态：后端已有服务实现，前端仍是路由壳。

### D2 - UI 交付文档的前端状态过期

`docs/ui-design/README.md` 原先写明“当前项目还没有前端工程目录”。仓库现在已有 `frontend/`，因此已更新为：UI 交付文档领先于当前运行中的路由壳前端实现。

### D3 - 缺少顶层文档索引

已新增 `docs/README.md`，作为文档地图和维护入口。

### D4 - OpenAPI 与 Controller 不同步

`docs/openapi/openapi-v1.yaml` 仍包含 `/api/public/competitions`、`/api/public/teams`、`/api/public/matches`、`/api/public/search` 等当前 Controller 中不存在的公开路径；当前已实现的后台模块也远多于草案记录。已新增 `docs/openapi/README.md`，标记该草案在重新对齐前不适合用于客户端生成或外部联调。

## 代码审查问题

### C1 - High - `/api/internal/**` 同步写接口未认证

证据：

- `backend/src/main/java/com/worldcup/dataplatform/auth/security/AdminAuthenticationFilter.java` 只过滤 `/api/admin/**`，并排除 `/api/admin/auth/login`。
- `backend/src/main/java/com/worldcup/dataplatform/sync/controller/InternalSyncJobController.java` 暴露多个 `/api/internal/sync-jobs/**` POST 接口。
- `InternalSyncJobController` 直接信任 `X-Actor`，没有认证、签名或内部令牌校验。

影响：只要能访问服务，就可能触发、上报、重试或死信重放同步任务，除非外部网关或私有网络边界已经强约束。上线前需要把它当成阻断风险处理，或明确记录基础设施保护条件。

### C2 - High - 角色和权限被返回，但未在端点级执行

证据：

- `AuthService` 会把角色和权限放入 `CurrentAdminUserResponse`。
- 迁移脚本初始化了多类 permissions 和 role_permissions。
- 后端 main 代码中没有发现 `@PreAuthorize`、`hasAuthority` 或等价权限校验。
- Controller 测试验证了 Bearer Token 存在性，但没有验证按角色拒绝访问。

影响：任何启用的管理员 token 看起来都可以调用所有已认证后台接口，包括写入、发布、回滚、规则和来源变更。这与已有 RBAC 数据模型不一致，多角色生产使用前必须补齐。

### C3 - Medium - 迁移脚本固定种子管理员账号

证据：

- `backend/src/main/resources/db/migration/V4__admin_auth_schema.sql` 插入用户名 `admin`、固定密码哈希，并授予 `SUPER_ADMIN`。

影响：默认账号对本地初始化有用，但共享环境或生产环境必须有轮换、禁用或环境驱动初始化机制。需要补充 bootstrap 生命周期文档，避免依赖稳定默认账号。

### C4 - Medium - 测试 schema 绕过 Flyway

证据：

- `backend/src/test/resources/application-test.yml` 设置 `spring.flyway.enabled: false`。
- 多个测试通过 `@Sql` 加载 `backend/src/test/resources/sql/foundation-test-schema.sql`。

影响：当前服务测试有价值，但不能证明 Flyway 迁移链能在生产相近 schema 上成功执行。建议增加专门的迁移测试或 CI 任务，使用 MySQL 兼容环境跑 Flyway。

### C5 - Medium - 数据库迁移未声明外键约束

证据：

- 在 `backend/src/main/resources/db/migration` 中搜索 `FOREIGN KEY`、`REFERENCES`、`CONSTRAINT` 未发现数据库级关系约束。

影响：事实、证据、审核任务、发布记录和管理员角色映射的引用完整性依赖应用层。若这是为了采集灵活性，需要明确记录设计理由，并增加数据完整性巡检或清理机制。

### C6 - Medium - API 契约和前端路由壳没有对齐当前公开 API

证据：

- 前端路由指向 `/competitions/1`、`/teams/10`、`/players/100`、`/matches`。
- 当前后端公开接口是 `/api/public/snapshots`、`/api/public/snapshots/{entityType}/{entityId}`、`/api/public/snapshots/{entityType}/{entityId}/facts`、`/api/public/players/{playerId}` 和 dictionaries。

影响：前端可以构建，但后续联调需要明确 route-to-API 映射。当前路由壳不能视为已经验证过的后端契约。

## 建议下一步

1. 确定 `/api/internal/**` 的安全契约：仅内网、签名内部令牌，或纳入认证接口。
2. 为后台端点增加权限执行逻辑，并补充低权限角色 forbidden 测试。
3. 按当前 Controller 重新对齐 `docs/openapi/openapi-v1.yaml`。
4. 增加 Flyway 迁移验证路径，避免只依赖手写 H2 测试 schema。
5. 补充默认管理员账号 bootstrap 生命周期：初始密码来源、轮换和生产禁用规则。
