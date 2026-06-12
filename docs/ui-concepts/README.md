# UI 概念图目录

本目录存放 2026 FIFA World Cup 数据平台的页面级 UI 设计稿。

正式 UI 设计交付文档见：`../ui-design/README.md`。

## 当前推荐查看

- `frontend/`：用户端前台界面，深色体育数据视觉。
- `admin-images/`：后台管理界面推荐版，使用 images 生成，高保真、浅色办公工作台、一页一张独立 PNG。
- 根目录 `00-25` PNG：历史探索稿，仅作为结构和覆盖范围参考，不再作为视觉推荐稿。

当前做视觉确认时请优先查看 `frontend/` 和 `admin-images/`。根目录下早期图片不进入 v1.0 视觉验收。

---

## 用户端前台：`frontend/`

- `01-home.png`：首页
- `02-competition-detail.png`：赛事详情
- `03-team-detail.png`：球队详情
- `04-player-profile.png`：球员详情
- `05-match-schedule.png`：赛程页
- `06-team-comparison.png`：双队对比（v1.1 预留）
- `07-bench-impact.png`：替补影响力分析（v1.1 预留）

## 后台管理推荐版：`admin-images/`

这批图使用 images 生成，不是代码绘制拼图。每个后台页面都是一张独立 PNG，风格上采用深色赛事导航与浅色高密度工作区，适合后台长时间工作。

- `01-admin-dashboard-imagegen.png`：后台运营总览
- `02-admin-fact-review-imagegen.png`：事实审核详情
- `03-admin-data-operations-imagegen.png`：数据运营与采集管线
- `04-admin-review-queue-imagegen.png`：审核队列
- `05-admin-conflict-center-imagegen.png`：冲突处理中心
- `06-admin-entity-management-imagegen.png`：实体管理
- `07-admin-publication-management-imagegen.png`：发布管理
- `08-admin-sources-rules-imagegen.png`：来源与规则管理
- `09-admin-team-editor-imagegen.png`：球队编辑
- `10-admin-player-editor-imagegen.png`：球员编辑
- `11-admin-match-editor-imagegen.png`：比赛编辑
- `12-admin-evidence-library-imagegen.png`：证据库
- `13-admin-users-permissions-imagegen.png`：用户与权限
- `14-admin-system-settings-imagegen.png`：系统设置
- `15-admin-ingestion-tasks-imagegen.png`：采集任务
- `16-admin-ingestion-run-log-imagegen.png`：采集运行日志
- `17-admin-competition-management-imagegen.png`：赛事管理
- `18-admin-audit-log-imagegen.png`：审计日志
- `19-admin-monitoring-reports-imagegen.png`：监控与报表
- `20-admin-workflow-automation-imagegen.png`：自动化工作流

## 后台旧结构参考：根目录历史 PNG

根目录下的后台 PNG 是之前用代码绘制的探索稿，用来参考页面覆盖范围和信息结构，不建议作为最终视觉风格依据。

- `10-admin-dashboard.png`：后台工作台
- `11-admin-ingestion-tasks.png`：采集任务列表
- `12-admin-ingestion-log.png`：采集任务详情 / 日志
- `13-admin-conflict-list.png`：冲突处理列表
- `14-admin-conflict-detail.png`：冲突处理详情
- `15-admin-competition-management.png`：赛事管理
- `16-admin-team-editor.png`：球队编辑
- `17-admin-player-editor.png`：球员编辑
- `18-admin-match-editor.png`：比赛编辑
- `19-admin-evidence-library.png`：证据管理
- `20-admin-publication-log.png`：发布管理
- `21-admin-source-management.png`：来源管理
- `22-admin-rules-management.png`：规则管理
- `23-admin-users-permissions.png`：用户与权限
- `24-admin-audit-log.png`：审计日志
- `25-admin-system-settings.png`：系统设置

## 生成脚本

- `tools/generate_admin_ui_concepts.py`：旧深色后台 PNG 生成脚本，输出到 `docs/ui-concepts/`。
- `tools/generate_admin_light_ui_concepts.py`：旧浅色后台 PNG 生成脚本，历史输出目录当前未保留。
- `tools/generate_admin_v2_ui_pages.py`：旧后台结构参考 PNG 生成脚本，历史输出目录当前未保留。
