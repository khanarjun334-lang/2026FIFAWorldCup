# 用户端前台页面规格

用户端面向球迷、媒体、分析师和普通访问者。核心目标是快速理解赛事、球队、球员和比赛趋势，同时保持强烈的世界杯视觉识别。

## 版本范围

v1.0 只进入开发和验收以下页面： 首页、赛事详情、球队详情、球员详情、赛程页，以及已发布事实的证据摘要入口。

双队对比、位置 PK、替补影响力分析属于 v1.1 预留能力。本文件保留其设计说明用于后续扩展，但 v1.0 不注册对应路由、不暴露对应前台接口、不作为首版验收项。

## 信息架构

```mermaid
flowchart TD
  Home["首页 /"] --> Competition["赛事详情 /competitions/:id"]
  Home --> Schedule["赛程 /matches"]
  Competition --> Team["球队详情 /teams/:id"]
  Competition --> Match["比赛详情 /matches/:id"]
  Team --> Player["球员详情 /players/:id"]
  Team -. v1.1 .-> Compare["双队对比 /compare?teamA=&teamB="]
  Match -. v1.1 .-> Compare
  Player -. v1.1 .-> Bench["替补影响力 /insights/bench-impact"]
```

## 全局导航

- v1.0 顶部导航：赛事、球队、球员、赛程、搜索。
- v1.1 可增加数据洞察入口。
- 搜索支持球队、球员、比赛、场馆。
- 当前赛事上下文默认是 2026 FIFA World Cup。
- 用户端无需后台式侧边栏，保持沉浸式体育数据门户体验。

## 页面清单

### 1. 首页

图片：`../ui-concepts/frontend/01-home.png`

目的：

- 建立产品第一印象。
- 展示世界杯核心入口、实时比赛、热门球队和关键数据。

主要模块：

- 顶部赛事品牌和全局搜索。
- 首屏赛事概览：倒计时、比赛数量、球队数量、实时状态。
- Featured match：当前重点比赛或下一场焦点战。
- Live data cards：进球、射门、控球、阵容、伤停等动态指标。
- 快速入口：赛程、球队、球员、数据洞察。

关键交互：

- 点击比赛卡进入比赛详情。
- 点击球队进入球队详情。
- 搜索结果支持键盘上下选择和回车跳转。
- 实时数据区域需要刷新状态，避免用户误以为数据静止。

组件拆分建议：

- `HeroTournamentPanel`
- `LiveMatchCard`
- `TournamentMetricGrid`
- `FeaturedTeamStrip`
- `GlobalSearch`

### 2. 赛事详情

图片：`../ui-concepts/frontend/02-competition-detail.png`

目的：

- 展示世界杯完整结构，包括分组、赛程、淘汰赛和赛事统计。

主要模块：

- 赛事基本信息：主办国、日期、球队、比赛数。
- 分组积分榜。
- 淘汰赛 bracket。
- 赛事关键数据：进球、黄牌、红牌、场均进球。
- 赛事新闻或官方更新。

关键交互：

- 分组、淘汰赛、赛程、统计之间使用 tabs。
- 点击球队跳转球队详情。
- 点击比赛跳转比赛详情或赛程页定位。

组件拆分建议：

- `CompetitionHeader`
- `GroupStandingsGrid`
- `KnockoutBracket`
- `CompetitionStatsPanel`
- `MatchdayTimeline`

### 3. 球队详情

图片：`../ui-concepts/frontend/03-team-detail.png`

目的：

- 给用户一个完整的球队数据中心，支持阵容、战术、赛程和近期表现查看。

主要模块：

- 球队头部：队徽、国家、排名、教练、主场。
- 首发阵型球场图。
- 球员名单和关键球员。
- 近期战绩、比赛日程、数据雷达。
- 球队新闻和数据标签。

关键交互：

- 阵型图上点击球员进入球员详情。
- 球员名单支持位置筛选。
- 对比按钮在 v1.0 隐藏或禁用；v1.1 再进入双队对比页。

组件拆分建议：

- `TeamProfileHeader`
- `FormationPitch`
- `SquadTable`
- `TeamPerformanceRadar`
- `RecentMatchesList`

### 4. 球员详情

图片：`../ui-concepts/frontend/04-player-profile.png`

目的：

- 展示球员资料、能力、比赛表现和职业数据。

主要模块：

- 球员视觉头部：照片、姓名、国家、俱乐部、号码。
- 能力雷达：速度、射门、传球、盘带、防守、身体。
- 当前赛事数据：出场、进球、助攻、评分、分钟数。
- 比赛日志和职业履历。
- 相关球员；同位置比较入口在 v1.1 开启。

关键交互：

- 数据维度切换：当前赛事、国家队、俱乐部、职业生涯。
- 点击比赛日志进入比赛详情。
- 点击球队徽章进入球队详情。

组件拆分建议：

- `PlayerHero`
- `AttributeRadar`
- `PlayerStatsGrid`
- `CareerTimeline`
- `MatchLogTable`

### 5. 赛程页

图片：`../ui-concepts/frontend/05-match-schedule.png`

目的：

- 帮助用户查找比赛、按日期/阶段/球队筛选赛程。

主要模块：

- 日期切换器。
- 阶段筛选：小组赛、16 强、8 强、半决赛、决赛。
- 比赛列表卡片。
- 场馆和开球时间。
- 直播/数据状态。

关键交互：

- 日期横向滚动或日历选择。
- 筛选组合后 URL 参数同步。
- 比赛卡支持收藏、提醒、查看详情。

组件拆分建议：

- `ScheduleDateStrip`
- `StageFilterTabs`
- `MatchScheduleCard`
- `VenueBadge`
- `MatchStatusPill`

### 6. 双队对比（v1.1 预留）

图片：`../ui-concepts/frontend/06-team-comparison.png`

目的：

- 对比两支球队的实力、近期表现、阵容和关键指标。

主要模块：

- Team A / Team B 选择器。
- 综合指标对比：排名、胜率、进球、失球、控球、射门。
- 雷达图或条形对比。
- 关键球员对比。
- 历史交锋和预测摘要。

关键交互：

- 支持替换任一球队。
- 支持按赛事阶段或时间范围过滤。
- 点击指标查看解释或数据来源。

组件拆分建议：

- `TeamCompareSelector`
- `HeadToHeadSummary`
- `ComparisonMetricRows`
- `KeyPlayerComparison`
- `PredictionNote`

### 7. 替补影响力分析（v1.1 预留）

图片：`../ui-concepts/frontend/07-bench-impact.png`

目的：

- 面向深度球迷和分析师，展示替补球员对比赛走势的影响。

主要模块：

- 替补影响力排行榜。
- 时间轴：换人发生时间与之后指标变化。
- 替补球员贡献：进球、助攻、关键传球、压迫、跑动。
- 团队层面变化：xG、控球、射门、阵型。

关键交互：

- 选择比赛后刷新替补影响曲线。
- 点击球员进入球员详情。
- 指标解释使用 tooltip，不占用主界面空间。

组件拆分建议：

- `BenchImpactLeaderboard`
- `SubstitutionTimeline`
- `ImpactMetricChart`
- `PlayerImpactCard`
- `InsightTooltip`

## 响应式规则

### 桌面

- 主内容最大宽度 1440px。
- 重点数据和图表并排展示。
- 球场图、bracket、雷达图保持完整比例。

### 平板

- 两列布局降为主列 + 次级模块。
- 表格转为卡片列表或横向滚动。

### 手机

- 首页保留品牌首屏和核心入口。
- 复杂图表转为摘要卡 + 详情展开。
- 阵型图和 bracket 横向滚动，不压缩到不可读。

## 前台验收标准

- 首屏必须有明确的世界杯视觉信号。
- 所有球队、球员、比赛入口可互相跳转。
- 表格、图表、球场图在 1366px 宽度下不重叠。
- 手机端不出现文字溢出按钮或卡片边界。
- 数据加载、空数据、接口错误都有明确状态。
- v1.0 验收不包含双队对比、位置 PK、替补影响力分析。
