# 赛事数据库平台：前端组件拆分与页面骨架文档

**版本**：v1.0  
**依赖文档**：
- `2026-06-11-sports-database-platform-prd.md`
- `2026-06-11-sports-database-platform-prd-appendix.md`
- `2026-06-11-sports-database-platform-page-prototype.md`
- `2026-06-11-sports-database-platform-database-schema.md`
- `2026-06-11-sports-database-platform-api-spec.md`
- `2026-06-11-sports-database-platform-tech-architecture.md`

**用途**：定义前端页面骨架、组件复用方式、布局拆分与交互建议，供 UI 与前端开发落地使用。

**文档优先级说明**：本文件保留早期页面骨架。v1.0 开发以 `2026-06-12-sports-database-platform-complete-ui-design.md` 和 `2026-06-11-sports-database-platform-prd.md` 为准；双队对比、位置 PK、替补分析均为 v1.1，不进入 v1.0 首期排期。

---

## 1. 前端设计原则

1. **视觉优先**
   - 球员海报、球队徽章、球场对位、能力图是核心视觉锚点。

2. **信息分层清晰**
   - 第一层看海报和标题
   - 第二层看能力和阵容
   - 第三层看细节数据和证据摘要

3. **组件复用优先**
   - 球员卡、球队卡、对比卡、赛程卡应抽象成通用组件。

4. **前台只读发布态**
   - 页面只展示审核后的数据，不展示待审冲突信息。

5. **响应式布局**
   - 桌面端优先，兼顾平板与移动端的基础可用性。

---

## 2. 前端技术建议

### 2.1 框架建议
- React 18
- TypeScript
- Vite
- 配合组件化开发

### 2.2 通用建议
- 状态管理：Zustand
- 路由：React Router
- 请求层：统一 API Client
- 图表：ECharts 或 Recharts，用于六边形能力图、对比图
- 样式方案：Tailwind CSS + CSS Modules

### 2.3 页面风格建议
- 体育感强
- 黑、绿、白或深色主题更适合球场和球员海报
- 强调图像与比分/能力对比

---

## 3. 全局组件拆分

### 3.1 布局组件

#### `AppLayout`
- 全局壳组件
- 包含顶部导航、侧边栏、内容区
- 用于前台和后台统一框架

#### `TopNav`
- 赛事切换
- 搜索入口
- 用户入口
- 导航菜单

#### `SideMenu`
- 后台导航菜单
- 采集、审核、发布、配置入口

---

### 3.2 通用展示组件

#### `EntityCard`
- 通用实体卡片
- 可用于球队、球员、赛事预览

#### `PosterCard`
- 球员海报展示组件
- 包含头像、国旗、球队徽章、身价标签

#### `MetricRadar`
- 六边形能力图组件
- 支持不同位置模板

#### `TagList`
- 标签列表
- 用于角色标签、状态标签、战术标签

#### `DataBlock`
- 右侧资料块
- 用于荣誉、履历、身价、状态等信息

#### `EvidenceSummary`
- 证据来源摘要组件
- 用于展示已发布事实的来源数与状态摘要

#### `MatchCard`
- 比赛卡片组件
- 用于赛程页和赛事摘要区

#### `TeamBadge`
- 队徽或国旗组件

---

### 3.3 分析组件

#### `FieldView`
- 绿茵球场视图
- 展示两队阵型与位置
- 支持点击位置触发 PK

#### `PositionPKCard`
- 位置对位卡
- 左右球员对比
- 展示能力差异与结论

#### `ComparisonSummary`
- 对比总结组件
- 显示优势方、结论和关键看点

#### `BenchImpactPanel`
- 替补影响力面板
- 显示替补名单与功能标签

#### `SquadFormationGrid`
- 阵容网格展示
- 显示首发和替补球员

---

## 4. 页面骨架拆分

## 4.1 首页

### 页面结构
- 顶部导航
- 主视觉 Banner
- 赛事入口区
- 热门球队区
- 热门球星区
- 今日赛程区

### 主要组件
- `TopNav`
- `HeroBanner`
- `CompetitionCard`
- `EntityCard`
- `MatchCard`

---

## 4.2 赛事页

### 页面结构
- 赛事头部信息
- 阶段概览
- 参赛队伍列表
- 赛程概览
- 热门球员推荐

### 主要组件
- `CompetitionHeader`
- `StageTimeline`
- `TeamGrid`
- `MatchCard`

---

## 4.3 球队页

### 页面结构
- 球队头部信息
- 首发阵容区
- 替补席区
- 关键球员区
- 赛程区

### 主要组件
- `TeamHeader`
- `SquadFormationGrid`
- `BenchImpactPanel`
- `EntityCard`
- `MatchCard`

### 交互
- 点击球员进入球员详情页
- 点击球队对比按钮进入双队对比页

---

## 4.4 球员详情页

### 页面结构
- 左侧海报区
- 右上能力图区
- 右下信息区
- 底部证据摘要与相关对比入口

### 主要组件
- `PosterCard`
- `MetricRadar`
- `DataBlock`
- `TagList`
- `EvidenceSummary`

### 交互
- 点击“对比”进入同位置 PK 页面
- 点击海报查看高清图
- 点击球队徽章跳转球队页

---

## 4.5 双队对比页（v1.1）

### 页面结构
- 顶部球队信息
- 中央球场视图
- 右侧对位摘要
- 底部位置 PK 列表

### 主要组件
- `FieldView`
- `ComparisonSummary`
- `PositionPKCard`
- `BenchImpactPanel`

### 交互
- 点击球场位置打开 PK 卡
- 切换首发/替补视图
- 切换不同位置查看对位

---

## 4.6 替补分析页（v1.1）

### 页面结构
- 替补席列表
- 功能标签区
- 替补影响力概览
- 对比结果区

### 主要组件
- `BenchImpactPanel`
- `TagList`
- `PositionPKCard`

---

## 4.7 赛程页

### 页面结构
- 日期筛选栏
- 阶段筛选栏
- 比赛列表
- 重点比赛区域

### 主要组件
- `MatchCard`
- `FilterBar`
- `StageTimeline`

---

## 5. 后台页面骨架

### 5.1 采集任务页
- `TaskList`
- `TaskStatusBadge`
- `RetryButton`

### 5.2 待审队列页
- `FactList`
- `ConflictBadge`
- `ReviewActionBar`

### 5.3 审核详情页
- `FactDetailPanel`
- `EvidenceList`
- `ConflictCompareTable`
- `ReviewActionBar`

### 5.4 来源管理页
- `SourceTable`
- `SourceForm`

### 5.5 规则管理页
- `RuleTable`
- `RuleEditor`

### 5.6 发布记录页
- `PublicationList`
- `VersionTimeline`

---

## 6. 路由建议

### 前台路由
- `/` 首页
- `/competitions/:id` 赛事页
- `/teams/:id` 球队页
- `/players/:id` 球员详情页
- `/compare/teams` 双队对比页（v1.1，v1.0 不注册正式入口）
- `/compare/positions` 位置对位页（v1.1，v1.0 不注册正式入口）
- `/bench/:teamId` 替补分析页（v1.1，v1.0 不注册正式入口）
- `/matches` 赛程页

### 后台路由
- `/admin/tasks`
- `/admin/reviews`
- `/admin/facts/:id`
- `/admin/sources`
- `/admin/rules`
- `/admin/publications`

---

## 7. 组件复用策略

### 7.1 通用卡片复用
- 球员卡和球队卡都基于 `EntityCard` 做封装

### 7.2 对比组件复用
- 球员对比和球队对比共用 `PositionPKCard` 与 `ComparisonSummary`

### 7.3 展示组件复用
- 海报、能力图、标签列表、数据块在多个页面复用

---

## 8. 响应式策略

### 桌面端
- 适合作为首要体验
- 三栏式或左右分栏
- 高密度信息展示

### 平板端
- 保持卡片信息完整
- 适度折叠侧栏

### 移动端
- 以卡片堆叠为主
- 球场对位视图降级为列表或横向滑动

---

## 9. 视觉规范建议

1. 球员海报要足够大，形成主视觉锚点。
2. 能力图要与右侧资料区视觉平衡。
3. 球队对比页要让球场成为中心元素。
4. 结论区域要高亮，方便用户快速理解。
5. 后台页面优先考虑效率，不追求过强装饰性。

---

## 10. 前端实现顺序建议

1. 全局布局与路由
2. 公共组件库
3. 首页与赛事页
4. 球队页与球员详情页
5. 后台审核页
6. 其他配置页
7. 双队对比页（v1.1）
8. 替补分析页（v1.1）

---

## 11. 总结

本前端架构的核心是：
- 将球员海报、能力图、资料卡作为主展示模式
- 将绿茵球场对位作为核心分析交互
- 将审核后台做成高效率工作台
- 将组件设计成可复用、可组合、可扩展的结构

这样既符合体育内容的视觉特点，也能支撑赛事通用平台的长期演进。
