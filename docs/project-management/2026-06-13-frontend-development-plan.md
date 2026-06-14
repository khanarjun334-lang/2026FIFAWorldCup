# 前端开发任务计划

**日期**：2026-06-13
**对象**：前端工程师、后端工程师、测试、产品负责人
**当前基线**：2026-06-13 在 `frontend/` 执行 `npm run build` 通过。

## 1. 当前前端状态

前端工程已经存在且可以构建。

当前已实现：

- React 18、TypeScript、Vite、React Router。
- `App.tsx` 中有前台和后台路由壳。
- `api/client.ts` 只有健康检查请求。
- `styles/app.css` 提供基础壳层样式。

当前缺口：

- 未接入真实公开页数据。
- 未实现后台登录和 session。
- 未建立表格、表单、抽屉、Toast、Modal、Loading、Empty、Error 组件体系。
- 未基于 OpenAPI 或 route-to-api 矩阵建立 typed client。
- 未建立前端测试和浏览器冒烟检查。
- `/api/public/snapshots/{entityType}/{entityId}` 当前不是完整实体快照，前端在后端修复前不得用它拼装实体详情页。

## 2. 前端执行原则

- 直接做可用页面，不做营销式落地页。
- 前台只读发布态 API。
- 后台优先信息密度、表格、筛选、抽屉和固定操作区。
- 所有页面必须有 Loading、Empty、Error、Unauthorized 状态。
- v1.1 对比和分析页面不得进入 v1.0 导航。
- 不绑定未经后端确认的响应字段。
- 不把通用单条 snapshot 响应当成完整实体模型；公开页优先使用类型化 API，其次使用 `/facts` 列表接口。

## 3. 前端工作流分工

| 工作流 | 负责角色 | 目标 |
| --- | --- | --- |
| FE-F | 前端基础工程师 | App shell、路由、token、API 层、登录态、查询状态。 |
| FE-P | 前台页面工程师 | 首页、赛事、球队、球员、赛程、搜索。 |
| FE-A | 后台工作流工程师 | 登录、总览、采集、审核、证据、发布、来源/规则、审计。 |
| FE-Q | 前端质量工程师 | 构建、测试、截图验收、响应式和状态覆盖。 |

## 4. 路由范围

### v1.0 前台路由

| 路由 | 页面 | 所需 API |
| --- | --- | --- |
| `/` | 首页 | 赛事摘要、焦点比赛、搜索。 |
| `/competitions/:competitionId` | 赛事详情 | 赛事详情、赛程、球队列表。 |
| `/teams/:teamId` | 球队详情 | 球队详情、阵容、赛程。 |
| `/players/:playerId` | 球员详情 | 球员详情、画像、证据摘要。 |
| `/matches` | 赛程页 | 赛事赛程列表和筛选。 |
| `/matches/:matchId` | 比赛详情 | 比赛详情；后端 M1 稳定后进入。 |

### v1.0 后台路由

| 路由 | 页面 | 所需 API |
| --- | --- | --- |
| `/admin/login` | 后台登录 | Auth login。 |
| `/admin` | 运营总览 | 模块统计、健康状态，可先用真实模块聚合。 |
| `/admin/ingestion/tasks` | 采集任务 | Sync job list/detail。 |
| `/admin/ingestion/runs/:jobId` | 采集运行详情 | Sync job detail、retry、dead-letter replay。 |
| `/admin/reviews` | 审核队列 | Review task list。 |
| `/admin/reviews/:taskId` | 事实审核详情 | Review task、fact、evidence、decision。 |
| `/admin/conflicts` | 冲突处理 | Fact/evidence conflict list。 |
| `/admin/evidence` | 证据库 | Evidence list/detail。 |
| `/admin/sources` | 来源管理 | Source list/create/update/enable。 |
| `/admin/rules` | 规则管理 | Rule list/create/update/enable。 |
| `/admin/publication` | 发布管理 | Publication list/publish/rollback。 |
| `/admin/audit` | 审计日志 | Audit list/detail。 |
| `/admin/users` | 用户与权限 | Admin users、roles、permissions。 |

## 5. 任务拆解

### FE-F01：路由和布局拆分

**优先级**：P0
**依赖**：当前路由壳
**交付物**：独立的前台布局和后台布局。

验收标准：

- 前台使用顶部导航和响应式内容区。
- 后台使用侧边栏、顶部栏、面包屑和主工作区。
- v1.1 路由不显示在 v1.0 导航中。
- 未知路由显示清晰的 404 页面。

### FE-F02：设计 token 和基础组件

**优先级**：P0
**依赖**：UI 设计文档
**交付物**：共享 token 和基础组件。

验收标准：

- 色彩、字号、间距、边框、状态色符合 `docs/ui-design/visual-system.md`。
- 组件包含 Button、IconButton、Input、Select、StatusBadge、MetricCard、DataTable 壳、Drawer、Modal、Toast、Skeleton、EmptyState、ErrorState。
- 图标按钮使用 lucide 图标和 tooltip。
- 卡片圆角不超过 8px。

### FE-F03：API Client 和错误模型

**优先级**：P0
**依赖**：后端 route-to-api 矩阵
**交付物**：类型化 API client 基础层。

验收标准：

- 支持 base URL 配置。
- 处理统一 API 响应结构。
- 后台请求在登录后自动携带 `Authorization`。
- 错误状态可显示 `traceId`、`code`、`message`。
- public 和 admin API 模块分离。
- `GET /api/public/snapshots/{entityType}/{entityId}` 在后端语义修复前不得进入页面数据源白名单。

### FE-F04：服务端状态和登录态

**优先级**：P0
**依赖**：FE-F03
**交付物**：查询缓存和后台登录态。

验收标准：

- 服务端状态使用统一查询抽象。
- 后台 session 保存 token、当前用户、角色、权限。
- 退出登录清理 token 和受保护缓存。
- 未登录访问 `/admin/**` 会跳转 `/admin/login`。

### FE-P01：首页

**优先级**：P1
**依赖**：FE-F01、FE-F03、后端公开赛事/搜索 API
**交付物**：接入真实数据的前台首页。

验收标准：

- 展示世界杯视觉信号、赛事入口、关键发布态指标和导航卡片。
- 搜索能打开结果并跳转球队、球员、比赛、赛事。
- 有 Loading、Empty、Error 状态。
- 移动端不出现文字和按钮溢出。

### FE-P02：赛事详情页

**优先级**：P1
**依赖**：FE-P01、后端赛事 API
**交付物**：赛事详情和赛程概览。

验收标准：

- 展示赛事元信息、阶段概览、球队入口和比赛列表。
- 筛选条件可同步到 URL query。
- 球队和比赛链接使用稳定 ID。

### FE-P03：球队详情页

**优先级**：P1
**依赖**：后端球队 API
**交付物**：球队资料、阵容、赛程。

验收标准：

- 展示球队头部、阵容、关键球员、赛程、发布状态。
- 缺少阵型坐标时降级为列表展示。
- 点击球员进入球员详情。

### FE-P04：球员详情页

**优先级**：P1
**依赖**：公开球员详情、画像、证据摘要 API
**交付物**：球员资料页。

验收标准：

- 展示身份、俱乐部、身价、伤停、能力指标、标签、证据摘要。
- 缺少画像时显示明确空态。
- v1.1 对比入口隐藏或禁用，不产生路由承诺。

### FE-P05：赛程页

**优先级**：P1
**依赖**：后端比赛 API
**交付物**：可筛选赛程列表。

验收标准：

- 支持后端已提供的日期、阶段、状态、球队筛选。
- 筛选状态同步 URL query。
- 比赛卡展示阶段、球队、时间、场馆和状态。

### FE-A01：后台登录和受保护壳层

**优先级**：P0
**依赖**：FE-F04、后端 auth API
**交付物**：后台登录和受保护后台壳层。

验收标准：

- 登录成功后保存 token 和当前用户。
- `/admin/**` 除 `/admin/login` 外都需要登录。
- 权限数据可用于禁用或隐藏操作。
- 登录失败展示后端错误码、错误信息和 traceId。

### FE-A02：后台 DataTable 模式

**优先级**：P0
**依赖**：FE-F02
**交付物**：后台表格模式。

验收标准：

- 支持分页、排序钩子、筛选栏、行点击、行操作、Loading、Empty、Error。
- 1366px 宽度下主要操作不被遮挡。
- 审计和日志列表支持紧凑密度。

### FE-A03：审核队列和事实审核

**优先级**：P1
**依赖**：FE-A01、FE-A02、后端 review/fact/evidence API
**交付物**：审核工作流页面。

验收标准：

- 审核队列支持状态、类型、来源筛选。
- 审核详情展示 fact、evidence、冲突标记和决策动作。
- 通过、驳回、要求补证有确认和结果反馈。
- 无权限时动作明确禁用。

### FE-A04：采集任务和运行详情

**优先级**：P1
**依赖**：FE-A01、FE-A02、后端 sync API
**交付物**：同步任务列表和详情。

验收标准：

- 列表展示任务编码、来源、状态、批次、重试次数、最近运行、失败类型。
- 详情展示可用的运行元数据和错误信息。
- 重试、死信重放受权限和确认保护。

### FE-A05：证据、来源、规则、发布、审计页面

**优先级**：P1
**依赖**：FE-A01、FE-A02、对应后端 API
**交付物**：后台支撑页面。

验收标准：

- 证据页支持查询、筛选、关联事实展示。
- 来源页支持创建、更新、启停。
- 规则页支持创建、更新、启停。
- 发布页支持列表、发布、回滚确认。
- 审计页支持筛选和详情抽屉。

### FE-Q01：前端质量基线

**优先级**：P1
**依赖**：FE-F 系列任务
**交付物**：前端测试和浏览器验收基线。

验收标准：

- `npm run build` 保持通过。
- 有组件或路由测试覆盖 API Loading、Empty、Error。
- 有 Playwright 或等价冒烟检查覆盖前台和后台导航。
- 关键页面在 1366px、1024px、移动宽度下留存截图证据。

## 6. 前端里程碑

| 里程碑 | 前端目标 | 退出门槛 |
| --- | --- | --- |
| M0 基础 | FE-F01 到 FE-F04、FE-A01、FE-A02 | 后台壳层、API Client、登录态、表格模式完成；API 白名单排除不稳定单条 snapshot 详情接口。 |
| M1 前台页面 | FE-P01 到 FE-P05 | 前台页面读取类型化 API 并覆盖状态。 |
| M2 后台工作流 | FE-A03 到 FE-A05 | 核心后台工作流完成联调和权限态展示。 |
| M3 质量 | FE-Q01 和缺陷修复 | 构建、冒烟、响应式检查通过。 |
| M4 staging 候选 | 缺陷修复 | 无 v1.1 入口、无未确认 API 调用、无坏掉的受保护路由。 |

## 7. 前端完成定义

前端任务完成必须满足：

- `npm run build` 通过。
- 页面具备 Loading、Empty、Error、Unauthorized 状态。
- 前台只调用发布态公开 API。
- 后台写操作有确认和结果反馈。
- API 使用符合 route-to-api 矩阵。
- 桌面和移动端无文字溢出、按钮越界、内容重叠。
- v1.1 能力隐藏、禁用或明确排除。
