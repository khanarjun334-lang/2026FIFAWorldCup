# 2026 FIFA World Cup 数据平台 UI 设计交付

本目录是正式 UI 设计交付文档。图片资产在 `../ui-concepts/`，本目录负责说明页面结构、视觉规范、组件状态和开发落地规则。

## 交付范围

当前已完成一版完整高保真概念设计，但开发落地必须按 v1.0 / v1.1 分阶段处理：

- 用户端前台：5 个 v1.0 落地页面 + 2 个 v1.1 预留分析页面，见 `../ui-concepts/frontend/`
- 后台管理端：20 个页面级方向稿，v1.0 只实现核心数据治理工作流，见 `../ui-concepts/admin-images/`
- 视觉规范：颜色、排版、布局、组件、状态、可访问性
- 开发交接：推荐路由、组件拆分、响应式规则、验收清单

当前项目已经有 `frontend/` 工程目录，但运行中的前端仍是 v1.0 路由壳；本文档仍作为正式 UI 落地交付依据，用于把路由壳推进到完整页面实现。

## 文档索引

- [视觉设计系统](./visual-system.md)
- [用户端前台页面规格](./frontend-pages.md)
- [后台管理端页面规格](./admin-pages.md)
- [组件与状态规范](./components-states.md)
- [开发交接说明](./developer-handoff.md)

## 开发范围口径

本文档是 UI 设计交付，不替代开发范围冻结清单。若页面规格、图片资产与开发冻结清单冲突，以 `../superpowers/specs/2026-06-12-sports-database-platform-development-readiness.md` 为准。

v1.0 进入开发和验收：

- 用户端：首页、赛事详情、球队详情、球员详情、赛程页、已发布事实的证据摘要。
- 后台端：运营总览、采集任务与运行日志、审核队列、事实审核、冲突处理、证据库、发布管理、来源与规则管理、基础实体管理、审计日志。

v1.1 仅保留设计稿和组件预研：

- 用户端：双队对比、位置 PK、替补影响力分析。
- 后台端：监控与报表、自动化工作流、复杂权限运营、复杂分析报告生成。

## 设计定位

平台分为两个体验面：

- 用户端：面向球迷、媒体、数据分析用户。重点是赛事氛围、球员和球队数据展示、强视觉吸引力。
- 后台端：面向运营、审核、数据管理员。重点是长时间工作舒适度、信息密度、审核效率、状态反馈清晰。

用户端允许更强的深色体育视觉；后台端使用浅色主工作区，深色侧边栏和顶部赛事氛围只作为品牌框架。

## 图片资产目录

### 用户端前台

| 页面 | 阶段 | 图片 |
| --- | --- | --- |
| 首页 | v1.0 | `../ui-concepts/frontend/01-home.png` |
| 赛事详情 | v1.0 | `../ui-concepts/frontend/02-competition-detail.png` |
| 球队详情 | v1.0 | `../ui-concepts/frontend/03-team-detail.png` |
| 球员详情 | v1.0 | `../ui-concepts/frontend/04-player-profile.png` |
| 赛程页 | v1.0 | `../ui-concepts/frontend/05-match-schedule.png` |
| 双队对比 | v1.1 预留 | `../ui-concepts/frontend/06-team-comparison.png` |
| 替补影响力分析 | v1.1 预留 | `../ui-concepts/frontend/07-bench-impact.png` |

### 后台管理端

| 页面 | 图片 |
| --- | --- |
| 后台运营总览 | `../ui-concepts/admin-images/01-admin-dashboard-imagegen.png` |
| 事实审核详情 | `../ui-concepts/admin-images/02-admin-fact-review-imagegen.png` |
| 数据运营与采集管线 | `../ui-concepts/admin-images/03-admin-data-operations-imagegen.png` |
| 审核队列 | `../ui-concepts/admin-images/04-admin-review-queue-imagegen.png` |
| 冲突处理中心 | `../ui-concepts/admin-images/05-admin-conflict-center-imagegen.png` |
| 实体管理 | `../ui-concepts/admin-images/06-admin-entity-management-imagegen.png` |
| 发布管理 | `../ui-concepts/admin-images/07-admin-publication-management-imagegen.png` |
| 来源与规则管理 | `../ui-concepts/admin-images/08-admin-sources-rules-imagegen.png` |
| 球队编辑 | `../ui-concepts/admin-images/09-admin-team-editor-imagegen.png` |
| 球员编辑 | `../ui-concepts/admin-images/10-admin-player-editor-imagegen.png` |
| 比赛编辑 | `../ui-concepts/admin-images/11-admin-match-editor-imagegen.png` |
| 证据库 | `../ui-concepts/admin-images/12-admin-evidence-library-imagegen.png` |
| 用户与权限 | `../ui-concepts/admin-images/13-admin-users-permissions-imagegen.png` |
| 系统设置 | `../ui-concepts/admin-images/14-admin-system-settings-imagegen.png` |
| 采集任务 | `../ui-concepts/admin-images/15-admin-ingestion-tasks-imagegen.png` |
| 采集运行日志 | `../ui-concepts/admin-images/16-admin-ingestion-run-log-imagegen.png` |
| 赛事管理 | `../ui-concepts/admin-images/17-admin-competition-management-imagegen.png` |
| 审计日志 | `../ui-concepts/admin-images/18-admin-audit-log-imagegen.png` |
| 监控与报表 | `../ui-concepts/admin-images/19-admin-monitoring-reports-imagegen.png` |
| 自动化工作流 | `../ui-concepts/admin-images/20-admin-workflow-automation-imagegen.png` |

## 完成状态

这是一版完整 UI 方向稿和开发交付规格。v1.0 可进入工程骨架和核心页面实现准备；v1.1 页面只作为后续扩展参考，不进入首版排期或验收。后续实现时需要根据真实数据字段、权限模型和 `api-contracts.md` 返回结构做字段级校准。
