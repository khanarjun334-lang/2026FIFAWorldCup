# 后台管理端页面规格

后台面向数据管理员、审核员、运营负责人和系统管理员。设计目标是提高数据采集、审核、冲突处理、发布和审计效率。

## 版本范围

本文件覆盖 20 个后台方向稿，用于保证后台信息架构完整。v1.0 只进入开发和验收核心数据治理工作流：运营总览、采集任务、采集日志、审核队列、事实审核、冲突处理、实体管理、证据库、发布管理、来源与规则、审计日志，以及用户与系统设置的基础版本。

监控与报表、自动化工作流、复杂权限运营属于 v1.1 预留能力。设计稿可以保留，但不应影响 v1.0 排期。

## 后台信息架构

```mermaid
flowchart TD
  Dashboard["运营总览 /admin"] --> ReviewQueue["审核队列 /admin/reviews"]
  Dashboard --> DataOps["数据运营 /admin/data-operations"]
  DataOps --> IngestionTasks["采集任务 /admin/ingestion/tasks"]
  IngestionTasks --> IngestionLog["采集日志 /admin/ingestion/runs/:id"]
  ReviewQueue --> FactReview["事实审核 /admin/reviews/:id"]
  ReviewQueue --> ConflictCenter["冲突中心 /admin/conflicts"]
  ConflictCenter --> FactReview
  Dashboard --> EntityManagement["实体管理 /admin/entities"]
  EntityManagement --> Competition["赛事管理 /admin/competitions/:id"]
  EntityManagement --> Team["球队编辑 /admin/teams/:id"]
  EntityManagement --> Player["球员编辑 /admin/players/:id"]
  EntityManagement --> Match["比赛编辑 /admin/matches/:id"]
  Dashboard --> Evidence["证据库 /admin/evidence"]
  Dashboard --> Publication["发布管理 /admin/publication"]
  Dashboard --> Monitoring["监控与报表 /admin/monitoring"]
  Dashboard --> Workflow["自动化工作流 /admin/workflows"]
  Dashboard --> Users["用户与权限 /admin/users"]
  Dashboard --> Audit["审计日志 /admin/audit"]
  Dashboard --> Settings["系统设置 /admin/settings"]
```

## 全局布局

- 左侧深色导航：固定宽度，支持一级和二级菜单。
- 顶部栏：赛事切换、全局搜索、通知、用户菜单。
- 主工作区：浅色背景，内容以卡片、表格、抽屉和固定操作栏组织。
- 右侧详情区：审核、证据、审计、冲突页面优先使用右侧抽屉，避免跳转打断工作流。

## 推荐角色

| 角色 | 主要权限 |
| --- | --- |
| Data Admin | 全量数据管理、发布、系统配置 |
| Reviewer | 审核队列、事实审核、冲突处理 |
| Data Steward | 数据采集、证据库、实体校正 |
| Publisher | 发布管理、预览、回滚 |
| Auditor | 审计日志、报表查看、导出 |
| System Admin | 用户权限、系统设置、自动化 |

## 页面规格

### 1. 后台运营总览

图片：`../ui-concepts/admin-images/01-admin-dashboard-imagegen.png`

目的：

- 给管理员快速判断当天数据运营健康度、审核压力和发布风险。

核心模块：

- 关键指标：待审核、冲突数量、采集成功率、发布准备度。
- 运营趋势图：采集量、审核 SLA、错误率。
- 待处理工作队列。
- 近期活动和系统健康摘要。

主要操作：

- 跳转审核队列、冲突中心、采集任务、发布管理。
- 根据告警进入对应问题详情。

### 2. 事实审核详情

图片：`../ui-concepts/admin-images/02-admin-fact-review-imagegen.png`

目的：

- 审核单条事实是否可信、是否可发布。

核心模块：

- 事实摘要、实体关联、字段值。
- 来源证据链和原文摘录。
- 冲突来源对比。
- 审核动作：批准、驳回、标记冲突、请求更多证据。

主要操作：

- 切换证据来源。
- 查看前后版本。
- 写审核备注。
- 批准后进入发布候选。

### 3. 数据运营与采集管线

图片：`../ui-concepts/admin-images/03-admin-data-operations-imagegen.png`

目的：

- 管理整体数据流入、清洗、校验、入库和发布前处理。

核心模块：

- 管线阶段状态：抓取、解析、校验、去重、索引。
- 来源健康度。
- 队列积压和吞吐量。
- 异常任务和重试建议。

主要操作：

- 进入采集任务列表。
- 暂停/恢复管线。
- 调整来源优先级。

### 4. 审核队列

图片：`../ui-concepts/admin-images/04-admin-review-queue-imagegen.png`

目的：

- 让审核员高效处理待审核事实。

核心模块：

- 队列筛选：类型、来源、优先级、置信度、赛事阶段。
- 审核列表：事实、实体、来源、置信度、冲突状态。
- 右侧预览抽屉：证据、变更、推荐动作。

主要操作：

- 批量分配、批量批准、批量驳回。
- 点击行进入事实审核详情。
- 保存筛选视图。

### 5. 冲突处理中心

图片：`../ui-concepts/admin-images/05-admin-conflict-center-imagegen.png`

目的：

- 集中处理不同来源之间的数据冲突。

核心模块：

- 冲突列表：严重度、实体、字段、来源数量、影响范围。
- 冲突详情：候选值对比、证据可靠度、推荐值。
- 影响分析：会影响哪些页面和发布版本。

主要操作：

- 选择可信值。
- 合并来源。
- 标记为误报。
- 升级给高级审核员。

### 6. 实体管理

图片：`../ui-concepts/admin-images/06-admin-entity-management-imagegen.png`

目的：

- 统一管理赛事、球队、球员、比赛、场馆等实体。

核心模块：

- 实体类型筛选。
- 实体列表：完整度、发布状态、冲突数量、最近更新。
- 右侧详情预览。

主要操作：

- 新建实体。
- 批量导入。
- 进入具体编辑页。
- 查看实体关系图。

### 7. 发布管理

图片：`../ui-concepts/admin-images/07-admin-publication-management-imagegen.png`

目的：

- 管理草稿、预览、正式发布和回滚。

核心模块：

- 发布候选列表。
- 发布批次状态。
- 变更摘要。
- 风险和阻断项。

主要操作：

- 生成预览。
- 发布到用户端。
- 回滚版本。
- 查看发布日志。

### 8. 来源与规则管理

图片：`../ui-concepts/admin-images/08-admin-sources-rules-imagegen.png`

目的：

- 管理数据来源、可信度、抓取规则、校验规则。

核心模块：

- 来源列表：官方、媒体、数据供应商、社交、球迷站。
- 可靠度评分。
- 规则列表：字段校验、冲突权重、自动审核阈值。

主要操作：

- 新增来源。
- 调整来源优先级。
- 修改规则并测试。
- 启用/停用规则。

### 9. 球队编辑

图片：`../ui-concepts/admin-images/09-admin-team-editor-imagegen.png`

目的：

- 维护球队资料、阵容、阵型、赛程和发布状态。

核心模块：

- 球队基础信息和队徽上传。
- 阵型球场编辑器。
- 替补席和近期比赛。
- 证据完整度、发布准备度、冲突检查。

主要操作：

- 拖拽球员调整阵型。
- 添加/移除球员。
- 保存草稿、预览、发布球队。

### 10. 球员编辑

图片：`../ui-concepts/admin-images/10-admin-player-editor-imagegen.png`

目的：

- 维护球员资料、能力、职业履历和发布状态。

核心模块：

- 球员头像和身份字段。
- 属性编辑器和雷达图。
- 职业履历。
- 标签分类和公开预览。

主要操作：

- 修改属性并自动计算总评分。
- 添加职业记录。
- 检查证据链。
- 发布球员资料。

### 11. 比赛编辑

图片：`../ui-concepts/admin-images/11-admin-match-editor-imagegen.png`

目的：

- 维护比赛基础信息、比分、事件、阵容和状态。

核心模块：

- 比赛双方、场馆、阶段、开球时间。
- 比分和状态。
- 事件时间线。
- 阵容、换人、技术统计。

主要操作：

- 添加比赛事件。
- 修正比分和时间。
- 校验事件顺序。
- 发布比赛数据。

### 12. 证据库

图片：`../ui-concepts/admin-images/12-admin-evidence-library-imagegen.png`

目的：

- 查找、管理和复用所有事实证据。

核心模块：

- 证据搜索。
- 来源类型 tabs。
- 证据列表：来源、摘录、可靠度、冲突状态。
- 右侧证据详情：原文、截图、结构化抽取、关联事实。

主要操作：

- 关联事实。
- 标记冲突。
- 重新抓取。
- 查看原始来源。

### 13. 用户与权限

图片：`../ui-concepts/admin-images/13-admin-users-permissions-imagegen.png`

目的：

- 管理后台账号、角色、权限和访问范围。

核心模块：

- 用户列表。
- 角色和权限矩阵。
- 邀请状态和 MFA 状态。
- 最近登录和安全事件。

主要操作：

- 邀请用户。
- 修改角色。
- 禁用账号。
- 强制重置 MFA。

### 14. 系统设置

图片：`../ui-concepts/admin-images/14-admin-system-settings-imagegen.png`

目的：

- 配置平台级设置和集成。

核心模块：

- 环境、语言、时区。
- 安全策略。
- 上传限制。
- API 限流。
- 缓存、告警、集成、功能开关。

主要操作：

- 保存配置。
- 重置默认值。
- 管理集成。
- 修改危险区域设置。

### 15. 采集任务

图片：`../ui-concepts/admin-images/15-admin-ingestion-tasks-imagegen.png`

目的：

- 查看所有采集任务和运行状态。

核心模块：

- 来源、管线、状态、时间范围筛选。
- 任务表格：运行 ID、来源、状态、开始时间、耗时、吞吐量、记录数。
- 右侧队列健康和吞吐趋势。

主要操作：

- 手动触发采集。
- 停止运行中任务。
- 失败任务重试。
- 进入运行日志。

### 16. 采集运行日志

图片：`../ui-concepts/admin-images/16-admin-ingestion-run-log-imagegen.png`

目的：

- 分析某次采集运行的处理过程、日志、错误和产出。

核心模块：

- 运行摘要。
- 实时日志控制台。
- 运行时间线。
- 来源快照。
- 抽取实体统计。
- 错误与警告表。

主要操作：

- 下载日志。
- 重新运行。
- 只重跑失败记录。
- 升级给数据负责人。

### 17. 赛事管理

图片：`../ui-concepts/admin-images/17-admin-competition-management-imagegen.png`

目的：

- 维护世界杯赛事结构、分组、淘汰赛、场馆和赛程。

核心模块：

- 赛事元信息。
- 分组表 A-H。
- 淘汰赛预览。
- 场馆分配。
- 比赛日程。
- 发布准备度。

主要操作：

- 编辑赛事元数据。
- 编辑分组和晋级规则。
- 管理场馆。
- 发布赛事配置。

### 18. 审计日志

图片：`../ui-concepts/admin-images/18-admin-audit-log-imagegen.png`

目的：

- 追踪后台所有关键操作，支持合规和问题回溯。

核心模块：

- 变更指标。
- 日期、操作者、实体、动作、严重度筛选。
- 审计表格。
- 右侧事件详情：字段级 diff、审批链、关联证据。

主要操作：

- 导出日志。
- 生成合规报告。
- 请求回滚。
- 添加审计备注。

### 19. 监控与报表（v1.1 预留）

图片：`../ui-concepts/admin-images/19-admin-monitoring-reports-imagegen.png`

目的：

- 监控系统健康、SLA、来源可靠度和运营报表。

核心模块：

- 健康指标：可用性、API 延迟、采集吞吐、错误率、审核 SLA。
- 趋势图和来源可靠度图。
- 事件列表。
- 定时报表和快速报表。

主要操作：

- 导出报表。
- 添加监控组件。
- 查看告警规则。
- 进入事件详情。

### 20. 自动化工作流（v1.1 预留）

图片：`../ui-concepts/admin-images/20-admin-workflow-automation-imagegen.png`

目的：

- 配置数据质量、审核和发布自动化流程。

核心模块：

- 工作流画布：触发器、条件、AI 置信度、人审、发布动作。
- 节点工具栏。
- 活跃工作流列表。
- 测试运行面板。

主要操作：

- 拖拽节点编辑流程。
- 测试工作流。
- 保存草稿。
- 激活工作流。

## 后台通用交互规则

- 表格行点击打开详情；行内操作按钮只处理具体动作。
- 审核、证据、审计优先用右侧抽屉，不默认跳转新页面。
- 保存类操作使用蓝色主按钮；删除、回滚、重置使用红色危险按钮。
- 发布前必须经过预览状态。
- 自动化动作必须有测试运行结果后才允许激活。

## 后台验收标准

- v1.0 核心页面在菜单中都有明确入口；v1.1 预留页面不进入首版验收。
- 列表页必须有筛选、排序、分页、批量选择。
- 详情页必须有保存、预览、发布或返回队列的明确动作。
- 所有危险操作必须二次确认。
- 审核和发布流程必须保留审计记录。
- 表格在 1366px 宽度下不出现主要操作被遮挡。
