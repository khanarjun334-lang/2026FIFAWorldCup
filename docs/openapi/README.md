# OpenAPI 文档

`openapi-v1.yaml` 是当前平台 OpenAPI 草案。截至 2026-06-16，它已收敛到当前已实现的后端 Controller 子集；尚未实现的 v1.0 规划接口不会提前写入草案。

当前约束：

- 文档中的每个 `method + path` 必须能在当前 Spring MVC Controller 中找到。
- `OpenApiContractTests` 会读取 `docs/openapi/openapi-v1.yaml` 并校验文档路径是 Controller 映射的子集。
- teams、public match detail/global schedule、search、player profile/evidence-summary 和 admin competition 等尚未落地接口，需要在实现 Controller 和测试后再加入草案。
- `/api/admin/**` 当前已有 Bearer token + 端点级 RBAC；`/api/internal/**` 当前已有 Bearer token + HMAC 签名 + nonce 防重放。
- `docs/project-management/route-to-api-matrix.md` 已冻结当前前端路由、后端 API 和后台 RBAC 权限关系；新增或删除接口必须同步更新。

在生成客户端或对外联调前，仍需要按 BE-C01/BE-C02 继续补齐认证头、错误码和已实现接口的响应结构细节。
