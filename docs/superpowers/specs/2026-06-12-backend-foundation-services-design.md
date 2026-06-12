# 后端基础支撑服务第一轮设计

**日期**：2026-06-12  
**状态**：待评审  
**范围**：`common` 基础设施、`dictionary/status` 字典状态服务、`auth/user` 用户权限服务  
**不在本轮范围**：赛事、球队、球员、比赛、证据、审核、发布、同步任务、分析能力

---

## 1. 目标

第一轮后端开发先建立可复用的支撑层，让后续每个业务服务都能沿用同一套接口风格、错误处理、MyBatis 访问方式、状态字典和后台用户权限模型。

本轮完成后，后端应具备：

1. 统一 API 响应结构和错误码。
2. 统一异常处理、请求追踪和基础日志上下文。
3. 原生 MyBatis 的工程配置、Mapper 接口和 XML 组织方式。
4. 字典和状态码读取能力。
5. 后台用户、角色、权限、登录和当前用户查询的基础闭环。
6. 面向后续服务的测试样板。

---

## 2. 架构原则

后端继续采用模块化单体，不在第一轮拆成物理微服务。每个支撑服务使用独立包边界，未来需要拆分时可以平移为独立服务。

建议包结构：

```text
com.worldcup.dataplatform
├── common
│   ├── api
│   ├── error
│   ├── web
│   ├── mybatis
│   └── pagination
├── dictionary
│   ├── controller
│   ├── service
│   ├── mapper
│   ├── model
│   └── dto
└── auth
    ├── controller
    ├── service
    ├── mapper
    ├── model
    ├── dto
    └── security
```

`common` 不依赖任何业务模块。`dictionary` 只依赖 `common`。`auth` 可以依赖 `common`，并读取角色、权限、用户关联表。

---

## 3. 技术选择

持久层使用原生 MyBatis，不使用 MyBatis-Plus 和 JPA。

具体规则：

1. Mapper 接口放在各服务自己的 `mapper` 包。
2. XML 放在 `backend/src/main/resources/mapper/<module>/`。
3. 简单查询也写 XML，避免注解 SQL 分散。
4. JSON 字段第一轮不做复杂 TypeHandler，除非接口必须读取 JSON 字段。
5. 新表继续使用 Flyway 迁移。
6. 测试优先覆盖 Service 和 Controller 行为，再覆盖 Mapper SQL。

---

## 4. 第一轮服务边界

### 4.1 `common` 基础设施

职责：

- `ApiResponse<T>`：统一成功、失败响应。
- `ErrorCode`：统一错误码枚举，覆盖 `BAD_REQUEST`、`UNAUTHORIZED`、`FORBIDDEN`、`NOT_FOUND`、`CONFLICT`、`INTERNAL_ERROR`。
- `BusinessException`：业务异常基类。
- `GlobalExceptionHandler`：处理参数校验、业务异常和系统异常。
- `RequestIdFilter`：读取或生成 `X-Request-Id`，写入响应头和响应体 `traceId`。
- `PageRequest` / `PageResult<T>`：统一分页入参与出参。
- `MyBatisConfig`：Mapper 扫描、XML 位置和必要配置。

验收点：

- 所有新接口响应都包在统一结构里。
- 缺失或非法参数返回 `BAD_REQUEST`。
- 业务异常返回明确错误码。
- 每个响应都有 `traceId`。

### 4.2 `dictionary/status` 字典状态服务

职责：

- 读取 `dictionaries` 表。
- 按 `dictType` 查询启用字典项。
- 支持查询全部字典类型及其启用项。
- 为后续服务提供状态码校验基础。

接口建议：

- `GET /api/admin/dictionaries?dictType=competition_status`
- `GET /api/admin/dictionaries/grouped`
- `GET /api/public/dictionaries?dictType=competition_status`

第一轮只读，不做新增、编辑、停用。字典初始化继续通过 Flyway 管理。

验收点：

- 可以读取 `competition_status`、`publish_state`、`review_state`、`source_type`。
- 只返回 `enabled = true` 的数据。
- 按 `sort_order`、`id` 稳定排序。

### 4.3 `auth/user` 用户权限服务

职责：

- 建立后台用户表、用户角色关联表、角色权限关联表。
- 使用已有 `roles`、`permissions` 表作为角色和权限基础。
- 提供后台登录接口。
- 提供当前用户信息接口。
- 提供用户列表、角色列表、权限列表的基础读取接口。
- 为后续后台接口预留权限校验入口。

接口建议：

- `POST /api/admin/auth/login`
- `GET /api/admin/auth/me`
- `POST /api/admin/auth/logout`
- `GET /api/admin/users`
- `GET /api/admin/roles`
- `GET /api/admin/permissions`

登录方式：

- 第一轮使用用户名和密码登录。
- 密码只存储 BCrypt 哈希。
- 登录成功返回服务端生成的访问令牌。
- 令牌第一轮可使用数据库或内存可替换实现，不引入 OAuth、第三方登录或复杂刷新令牌体系。

权限方式：

- 第一轮只实现角色和权限的读取、聚合与登录后返回。
- 后续业务接口接入时，再逐步添加注解或拦截器级权限校验。
- `SUPER_ADMIN` 默认拥有所有权限。

验收点：

- 可以使用初始化管理员账号登录。
- `GET /api/admin/auth/me` 能返回用户、角色和权限。
- 未携带令牌访问后台受保护接口返回 `UNAUTHORIZED`。
- 角色和权限数据来自数据库，不硬编码在控制器里。

---

## 5. 数据库调整

现有表：

- `dictionaries`
- `roles`
- `permissions`

第一轮新增表：

```sql
CREATE TABLE admin_users (
  id BIGINT PRIMARY KEY,
  username VARCHAR(100) NOT NULL,
  display_name VARCHAR(255) NOT NULL,
  password_hash VARCHAR(255) NOT NULL,
  enabled BOOLEAN DEFAULT TRUE,
  last_login_at DATETIME NULL,
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL,
  UNIQUE KEY uk_admin_users_username (username),
  INDEX idx_admin_users_enabled (enabled)
);

CREATE TABLE admin_user_roles (
  id BIGINT PRIMARY KEY,
  user_id BIGINT NOT NULL,
  role_id BIGINT NOT NULL,
  created_at DATETIME NOT NULL,
  UNIQUE KEY uk_admin_user_roles_user_role (user_id, role_id),
  INDEX idx_admin_user_roles_user_id (user_id),
  INDEX idx_admin_user_roles_role_id (role_id)
);

CREATE TABLE role_permissions (
  id BIGINT PRIMARY KEY,
  role_id BIGINT NOT NULL,
  permission_id BIGINT NOT NULL,
  created_at DATETIME NOT NULL,
  UNIQUE KEY uk_role_permissions_role_permission (role_id, permission_id),
  INDEX idx_role_permissions_role_id (role_id),
  INDEX idx_role_permissions_permission_id (permission_id)
);

CREATE TABLE admin_access_tokens (
  id BIGINT PRIMARY KEY,
  token_hash VARCHAR(128) NOT NULL,
  user_id BIGINT NOT NULL,
  expires_at DATETIME NOT NULL,
  revoked_at DATETIME NULL,
  created_at DATETIME NOT NULL,
  UNIQUE KEY uk_admin_access_tokens_hash (token_hash),
  INDEX idx_admin_access_tokens_user_id (user_id),
  INDEX idx_admin_access_tokens_expires_at (expires_at)
);
```

初始化数据：

- 新增一个本地开发管理员账号。
- 将 `SUPER_ADMIN` 角色绑定到该账号。
- 将现有权限绑定给 `SUPER_ADMIN`。

本地开发密码不得写入文档明文。迁移脚本可以写入开发环境专用 BCrypt 哈希，并在 README 或环境说明中提示本地初始化账号仅用于开发。

---

## 6. API 响应约定

成功响应：

```json
{
  "success": true,
  "code": "0",
  "message": "ok",
  "data": {},
  "traceId": "request-id"
}
```

失败响应：

```json
{
  "success": false,
  "code": "UNAUTHORIZED",
  "message": "unauthorized",
  "data": null,
  "traceId": "request-id"
}
```

后台接口第一轮先要求：

- `X-Request-Id` 可选，缺失时服务端生成。
- 登录接口不要求 `Authorization`。
- 除登录、健康检查外，后台用户相关接口要求 `Authorization: Bearer <token>`。

---

## 7. 错误处理

第一轮固定错误映射：

| 场景 | HTTP 状态 | code |
|---|---:|---|
| 参数校验失败 | 400 | `BAD_REQUEST` |
| 未登录或令牌无效 | 401 | `UNAUTHORIZED` |
| 已登录但无权限 | 403 | `FORBIDDEN` |
| 资源不存在 | 404 | `NOT_FOUND` |
| 用户名或密码错误 | 401 | `UNAUTHORIZED` |
| 用户被停用 | 403 | `FORBIDDEN` |
| 业务冲突 | 409 | `CONFLICT` |
| 未预期异常 | 500 | `INTERNAL_ERROR` |

错误响应不返回密码哈希、令牌哈希、堆栈信息或数据库细节。

---

## 8. 测试策略

第一轮采用 TDD。

优先测试顺序：

1. `common` 的统一响应、异常处理和 requestId 行为。
2. `dictionary` 的按类型查询、启用过滤和排序。
3. `auth` 的登录成功、密码错误、禁用用户、令牌访问当前用户。
4. Mapper SQL 使用测试库或 Spring Boot 测试验证。

测试命令：

```powershell
$env:JAVA_HOME='D:\Java\JDK21'
$env:Path="$env:JAVA_HOME\bin;$env:Path"
mvn -f backend\pom.xml test
```

---

## 9. 后续接入方式

后续每个业务服务按同一节奏接入：

1. 新增模块包。
2. 新增 DTO、Service、Mapper、XML、Controller。
3. 返回统一 `ApiResponse`。
4. 使用 `BusinessException` 表达业务错误。
5. 需要后台保护的接口接入用户令牌解析。
6. 写接口再接入审计日志和幂等键。

---

## 10. 本轮不做

第一轮明确不做：

- OAuth、OIDC、第三方登录。
- 复杂组织架构、部门、数据范围权限。
- 完整 Spring Security RBAC 注解体系。
- 业务服务接口开发。
- 发布、审核、同步任务。
- 权限管理页面。
- 生产级密钥轮换和单点登录。

这些能力后续基于本轮用户、角色、权限和令牌基础逐步扩展。
