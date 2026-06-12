# 赛事数据库平台：结构化 Fact 模型设计

**版本**：v1.0  
**依赖文档**：
- `2026-06-11-sports-database-platform-database-schema.md`
- `2026-06-11-sports-database-platform-prd.md`
- `2026-06-11-sports-database-platform-api-spec.md`

**用途**：将原本过于泛化的事实模型升级为可验证、可版本化、可投影的结构化事实模型。

---

## 1. 问题说明

原始 `Fact` 仅使用 `fact_value` 文本会带来以下问题：
- 事实值难以校验
- 事实更新难以比较差异
- 事实发布难以字段级控制
- 查询和聚合不方便
- 版本追踪能力不足

因此需要将事实从“文本记录”升级为“结构化事实对象”。

---

## 2. Fact 的核心定义

### 2.1 结构
一个 Fact 应至少包含：
- 事实键 `fact_key`
- 值类型 `value_type`
- 结构化值 `value_json`
- 生效时间 `effective_at`
- 源哈希 `source_hash`
- 版本父节点 `version_parent_id`
- 审核状态 `review_state`
- 发布状态 `publish_state`

---

## 3. 事实分类建议

### 3.1 静态事实
变化较少，例如：
- 出生日期
- 国籍
- 身高体重
- 位置
- 现役俱乐部

### 3.2 动态事实
变化频繁，例如：
- 身价
- 伤病状态
- 停赛状态
- 赛程时间
- 首发与替补归属

### 3.3 事件事实
某个时间点发生的事件，例如：
- 转会
- 伤退
- 首发确认
- 比赛开始
- 赛果确认

---

## 4. 建议的 value_json 结构

### 4.1 单值事实
```json
{
  "value": "Manchester City",
  "unit": null,
  "confidence": 0.95
}
```

### 4.2 数值事实
```json
{
  "value": 45000000,
  "unit": "EUR",
  "confidence": 0.92
}
```

### 4.3 复合事实
```json
{
  "club": "Manchester City",
  "joinedAt": "2023-07-01",
  "contractEndsAt": "2027-06-30",
  "confidence": 0.91
}
```

---

## 5. 常用投影表建议

### 5.1 `player_current_club_projection`
- `player_id`
- `current_club`
- `effective_at`
- `fact_id`
- `published_version`

### 5.2 `player_market_value_projection`
- `player_id`
- `market_value`
- `currency`
- `effective_at`
- `fact_id`

### 5.3 `team_squad_projection`
- `team_id`
- `competition_id`
- `player_id`
- `squad_role`
- `is_starting`
- `fact_id`

### 5.4 `match_schedule_projection`
- `match_id`
- `scheduled_time`
- `stage_name`
- `status`
- `fact_id`

---

## 6. 版本控制建议

### 6.1 版本链
每次事实变化都应记录：
- 当前版本
- 父版本
- 生效时间
- 来源哈希

### 6.2 版本比较
系统可通过 `version_parent_id` 计算：
- 哪些字段变更了
- 哪些证据导致变化
- 是否需要重新审核

---

## 7. 发布策略

### 7.1 事实级发布
适用于：
- 球员身价
- 现役球队
- 伤病状态
- 赛程时间

### 7.2 实体级发布
适用于：
- 球员基础档案
- 球队阵容
- 赛事基础信息

### 7.3 组合发布
适用于：
- 球队对比报告
- 替补分析结果
- 位置 PK 报告

---

## 8. 审核建议

### 8.1 低风险事实
可自动进入弱审核或低优先级审核：
- 球员头像
- 球队徽章
- 非敏感静态字段

### 8.2 高风险事实
必须人工审核：
- 身价
- 转会
- 伤病
- 首发与替补
- 赛果变动

---

## 9. 结论

结构化 Fact 模型是平台可持续维护的关键。它既保留统一抽象能力，又能通过投影表和版本链支撑查询、比较和发布。
