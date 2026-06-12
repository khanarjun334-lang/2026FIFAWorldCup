# 开发交接说明

本项目当前没有实际前端工程目录，UI 交付以图片和 Markdown 规格文档为主。前端实现可以基于任意现代框架，但建议优先使用 React/Vue + 组件库基础能力，再按本文档定制视觉。

## 推荐实现顺序

1. 搭建前端工程和路由。
2. 建立设计 token：颜色、字体、间距、圆角、阴影。
3. 实现后台全局布局：侧边栏、顶部栏、主内容区、抽屉。
4. 实现后台通用组件：表格、筛选器、卡片、按钮、状态标签、表单、图表容器。
5. 实现后台 v1.0 核心流程：采集任务、审核队列、事实审核、冲突中心、证据库、发布管理、来源与规则、审计日志。
6. 实现用户端全局导航和首页。
7. 实现用户端 v1.0 页面：赛事详情、球队详情、球员详情、赛程页、证据摘要入口。
8. 补齐响应式、空状态、加载状态、错误状态和权限状态。
9. v1.1 再实现用户端对比、位置 PK、替补影响力分析，以及后台监控报表和自动化工作流。

后台应优先落地，因为页面数量更多、组件复用率更高。

## 推荐路由

### 用户端

| 路由 | 页面 | 阶段 |
| --- | --- | --- |
| `/` | 首页 | v1.0 |
| `/competitions/:competitionId` | 赛事详情 | v1.0 |
| `/teams/:teamId` | 球队详情 | v1.0 |
| `/players/:playerId` | 球员详情 | v1.0 |
| `/matches` | 赛程 | v1.0 |
| `/matches/:matchId` | 比赛详情，当前图片未单独出图，可由比赛编辑和赛程页延展 | v1.0 可选 |
| `/compare` | 双队对比 | v1.1 预留 |
| `/insights/bench-impact` | 替补影响力分析 | v1.1 预留 |

### 后台端

| 路由 | 页面 | 阶段 |
| --- | --- | --- |
| `/admin` | 后台运营总览 | v1.0 |
| `/admin/data-operations` | 数据运营与采集管线 | v1.0 |
| `/admin/ingestion/tasks` | 采集任务 | v1.0 |
| `/admin/ingestion/runs/:runId` | 采集运行日志 | v1.0 |
| `/admin/reviews` | 审核队列 | v1.0 |
| `/admin/reviews/:reviewId` | 事实审核详情 | v1.0 |
| `/admin/conflicts` | 冲突处理中心 | v1.0 |
| `/admin/entities` | 实体管理 | v1.0 |
| `/admin/competitions/:competitionId` | 赛事管理 | v1.0 |
| `/admin/teams/:teamId` | 球队编辑 | v1.0 |
| `/admin/players/:playerId` | 球员编辑 | v1.0 |
| `/admin/matches/:matchId` | 比赛编辑 | v1.0 |
| `/admin/evidence` | 证据库 | v1.0 |
| `/admin/publication` | 发布管理 | v1.0 |
| `/admin/audit` | 审计日志 | v1.0 |
| `/admin/users` | 用户与权限 | v1.0 基础版 |
| `/admin/settings` | 系统设置 | v1.0 基础版 |
| `/admin/monitoring` | 监控与报表 | v1.1 预留 |
| `/admin/workflows` | 自动化工作流 | v1.1 预留 |

## 组件拆分

### 基础组件

- `Button`
- `IconButton`
- `TextInput`
- `Select`
- `DateRangePicker`
- `Tabs`
- `Tag`
- `StatusBadge`
- `ProgressRing`
- `MetricCard`
- `DataTable`
- `Drawer`
- `Modal`
- `Toast`
- `Tooltip`
- `Skeleton`

### 后台布局组件

- `AdminShell`
- `AdminSidebar`
- `AdminTopbar`
- `AdminBreadcrumb`
- `AdminPageHeader`
- `ActionBar`
- `FilterBar`
- `DetailDrawer`

### 后台业务组件

- `ReviewQueueTable`
- `FactReviewPanel`
- `EvidenceChain`
- `ConflictResolver`
- `IngestionRunConsole`
- `EntityCompletenessPanel`
- `PublicationReadinessPanel`
- `AuditDiffViewer`
- `WorkflowCanvas`
- `FormationEditor`

### 用户端业务组件

- `PublicShell`
- `TournamentHero`
- `LiveMatchCard`
- `TeamHeader`
- `PlayerHero`
- `FormationPitch`
- `AttributeRadar`
- `ScheduleDateStrip`
- `MatchCard`
- `TeamComparison`（v1.1）
- `BenchImpactChart`（v1.1）

## 断点

| 名称 | 宽度 | 规则 |
| --- | --- | --- |
| Mobile | `< 768px` | 单列，复杂表格转卡片或横向滚动 |
| Tablet | `768-1199px` | 双列降级，右侧抽屉可全屏 |
| Desktop | `1200-1599px` | 标准布局 |
| Wide | `>= 1600px` | 可增加右侧信息栏或更宽图表 |

后台最小可用宽度建议为 `1280px`。低于该宽度时侧边栏可折叠。

## 数据模型建议

### 通用实体

- `Competition`
- `Team`
- `Player`
- `Match`
- `Venue`
- `Fact`
- `Evidence`
- `Source`
- `ReviewTask`
- `Conflict`
- `PublicationBatch`
- `AuditEvent`
- `IngestionRun`
- `Workflow`
- `User`
- `Role`

### 状态字段

建议所有核心实体保留：

- `id`
- `status`
- `updatedAt`
- `updatedBy`
- `publishedAt`
- `version`
- `evidenceCompleteness`
- `conflictCount`
- `reviewStatus`

## 素材使用

### 图片设计稿

- 用户端图片：`docs/ui-concepts/frontend/`
- 后台推荐图片：`docs/ui-concepts/admin-images/`
- 历史探索稿：`docs/ui-concepts/` 根目录下的 `00-25` PNG，仅作结构和覆盖范围参考，不作为最终视觉风格依据。

### 设计文档

- 正式设计入口：`docs/ui-design/README.md`
- 页面规格：`docs/ui-design/frontend-pages.md`、`docs/ui-design/admin-pages.md`
- 组件规范：`docs/ui-design/components-states.md`
- 视觉系统：`docs/ui-design/visual-system.md`

## 实现注意事项

1. 不要直接照搬 images 里的英文小字  
   图片是视觉方向，实际实现时应根据产品语言统一中英文。建议后台一级标题可用英文，字段和提示使用中文或全英文二选一。

2. 后台不能做成全深色  
   后台主工作区必须保留浅色，以保证长时间使用舒适度。

3. 表格优先于卡片堆叠  
   后台列表、审核、日志、审计等场景必须以表格为核心。

4. 危险操作必须二次确认  
   删除、回滚、重置、发布覆盖、停用来源都需要确认。

5. 状态必须可追踪  
   审核、发布、采集、冲突、审计都要记录操作人和时间。

6. 复杂页面不要一次性渲染全部数据  
   采集日志、证据库、审计日志需要分页、虚拟滚动或服务端查询。

## 页面验收清单

### 视觉

- 页面是否符合对应设计稿的视觉方向。
- 后台主工作区是否为浅色。
- 按钮、标签、图表状态色是否统一。
- 文字是否没有溢出和重叠。

### 交互

- 搜索、筛选、排序、分页是否可用。
- 行点击、抽屉、详情跳转是否明确。
- 保存、发布、删除等操作是否有反馈。
- 危险操作是否有确认。

### 状态

- Loading 状态。
- Empty 状态。
- Error 状态。
- Disabled/No permission 状态。
- Success/Warning/Danger 状态。

### 响应式

- 1366px 桌面宽度无布局重叠。
- 1024px 平板可折叠或横向滚动。
- 手机端核心用户端页面可读。
- 后台移动端至少支持查看和轻量审批，不强求完整编辑体验。

## 仍需产品确认的事项

- 产品最终语言：全中文、全英文、还是中英混合。
- 是否需要移动端后台。
- 实时数据刷新频率。
- 公开用户端是否需要登录、收藏、提醒等个人化功能。
- 事实审核是否允许 AI 自动建议和自动通过。
- 发布流程是否需要多级审批。
