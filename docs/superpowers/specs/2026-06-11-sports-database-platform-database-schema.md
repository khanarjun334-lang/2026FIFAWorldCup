# 赛事数据库平台：数据库表结构设计

**版本**：v1.0  
**依赖文档**：
- `2026-06-11-sports-database-platform-prd.md`
- `2026-06-11-sports-database-platform-prd-appendix.md`
- `2026-06-11-sports-database-platform-page-prototype.md`
- `2026-06-11-sports-database-platform-development-task-breakdown.md`
- `2026-06-11-sports-database-platform-tech-architecture.md`

**用途**：定义平台核心表结构、字段、关系和设计原则，供后端、数据库和接口实现使用。

---

## 1. 设计原则

1. **赛事通用**
   - 不为世界杯单独定制表结构，所有实体均服务于多赛事复用。

2. **事实与证据分离**
   - 业务事实、证据记录、审核记录、发布记录必须拆分存储。

3. **前台只读发布层**
   - 前台读取发布态数据，不直接读取待审或冲突数据。

4. **支持版本回溯**
   - 关键对象需要支持历史版本追踪，方便回滚与审计。

5. **位置模板可配置**
   - 球员能力维度和对比权重应通过配置表管理，而不是写死在代码中。

6. **发布快照不可变**
   - 发布结果必须保存不可变 JSON 快照与 hash，保证可回滚到真实历史状态。

7. **结构化事实优先**
   - Fact 模型应支持结构化字段和值类型，而不是只依赖纯文本事实值。

8. **采集任务可补偿**
   - 同步任务必须支持幂等、重试、死信与人工重跑。

---

## 2. 命名约定

- 统一使用英文表名。
- 主键使用 `id`，建议为雪花 ID 或 UUID。
- 通用审计字段：
  - `created_at`
  - `updated_at`
  - `deleted_at`（软删除可选）
- 状态字段统一使用枚举或字典码。

---

## 3. 核心表结构

## 3.1 `competitions` 赛事表

### 说明
赛事主表，承载世界杯、欧冠、亚洲杯等赛事。

### 字段
- `id` bigint / varchar PK
- `name` varchar(255) NOT NULL
- `type` varchar(50) NOT NULL
- `season` varchar(50) NOT NULL
- `host_region` varchar(255)
- `status` varchar(50) NOT NULL
- `stage_config` json
- `description` text
- `created_at` datetime
- `updated_at` datetime
- `deleted_at` datetime nullable

### 索引建议
- `idx_competitions_type_season(type, season)`
- `idx_competitions_status(status)`

---

## 3.2 `teams` 球队表

### 说明
球队主表，归属某个赛事或国家/地区。

### 字段
- `id` bigint / varchar PK
- `competition_id` FK -> competitions.id
- `name` varchar(255) NOT NULL
- `country` varchar(255)
- `flag_url` varchar(500)
- `coach_name` varchar(255)
- `formation` varchar(50)
- `group_name` varchar(50)
- `status` varchar(50)
- `publish_status` varchar(50)
- `created_at` datetime
- `updated_at` datetime
- `deleted_at` datetime nullable

### 索引建议
- `idx_teams_competition_id(competition_id)`
- `idx_teams_country(country)`
- `idx_teams_publish_status(publish_status)`

---

## 3.3 `players` 球员表

### 说明
球员主表，保存基础资料和展示基础信息。

### 字段
- `id` bigint / varchar PK
- `name` varchar(255) NOT NULL
- `avatar_url` varchar(500)
- `poster_url` varchar(500)
- `country` varchar(255)
- `position` varchar(100)
- `age` int
- `height_cm` decimal(5,2)
- `weight_kg` decimal(5,2)
- `current_club` varchar(255)
- `national_team` varchar(255)
- `market_value` decimal(18,2)
- `market_value_currency` varchar(20)
- `honors` json
- `career_history` json
- `injury_status` varchar(50)
- `suspension_status` varchar(50)
- `created_at` datetime
- `updated_at` datetime
- `deleted_at` datetime nullable

### 索引建议
- `idx_players_name(name)`
- `idx_players_country(country)`
- `idx_players_position(position)`
- `idx_players_current_club(current_club)`

---

## 3.4 `team_players` 球队球员关联表

### 说明
描述球员在某赛事、某球队中的归属关系，以及首发/替补等角色。

### 字段
- `id` bigint / varchar PK
- `team_id` FK -> teams.id
- `player_id` FK -> players.id
- `competition_id` FK -> competitions.id
- `squad_role` varchar(50) NOT NULL
- `shirt_number` varchar(20)
- `is_starting` boolean default false
- `position_override` varchar(100)
- `created_at` datetime
- `updated_at` datetime

### 索引建议
- `idx_team_players_team_id(team_id)`
- `idx_team_players_player_id(player_id)`
- `idx_team_players_competition_id(competition_id)`
- `idx_team_players_role(squad_role)`

---

## 3.5 `matches` 比赛表

### 说明
记录赛事内具体比赛信息。

### 字段
- `id` bigint / varchar PK
- `competition_id` FK -> competitions.id
- `stage_name` varchar(100)
- `matchday` varchar(50)
- `home_team_id` FK -> teams.id
- `away_team_id` FK -> teams.id
- `match_time` datetime
- `venue` varchar(255)
- `home_score` int nullable
- `away_score` int nullable
- `status` varchar(50)
- `key_events` json
- `created_at` datetime
- `updated_at` datetime
- `deleted_at` datetime nullable

### 索引建议
- `idx_matches_competition_id(competition_id)`
- `idx_matches_match_time(match_time)`
- `idx_matches_teams(home_team_id, away_team_id)`
- `idx_matches_status(status)`

---

## 3.6 `schedule_items` 赛程表

### 说明
赛程项可用于尚未完成的比赛安排、赛程变更和阶段展示。

### 字段
- `id` bigint / varchar PK
- `competition_id` FK -> competitions.id
- `team_id` FK -> teams.id nullable
- `match_id` FK -> matches.id nullable
- `title` varchar(255)
- `scheduled_time` datetime
- `stage_name` varchar(100)
- `status` varchar(50)
- `source_note` varchar(500)
- `created_at` datetime
- `updated_at` datetime

### 索引建议
- `idx_schedule_items_competition_id(competition_id)`
- `idx_schedule_items_scheduled_time(scheduled_time)`

---

## 4. 事实与证据模型

## 4.1 `facts` 事实表

### 说明
平台最核心的抽象表，保存所有待审和已确认的结构化业务事实。

### 字段
- `id` bigint / varchar PK
- `entity_type` varchar(50) NOT NULL
- `entity_id` varchar(100) NOT NULL
- `fact_key` varchar(100) NOT NULL
- `value_type` varchar(50) NOT NULL
- `value_json` json NOT NULL
- `effective_at` datetime nullable
- `source_hash` varchar(128)
- `version_parent_id` bigint nullable
- `confidence` decimal(5,2)
- `review_state` varchar(50) NOT NULL
- `publish_state` varchar(50) NOT NULL
- `current_version` int default 1
- `summary` varchar(500)
- `created_at` datetime
- `updated_at` datetime
- `deleted_at` datetime nullable

### 索引建议
- `idx_facts_entity(entity_type, entity_id)`
- `idx_facts_fact_key(fact_key)`
- `idx_facts_review_state(review_state)`
- `idx_facts_publish_state(publish_state)`
- `idx_facts_source_hash(source_hash)`

---

## 4.2 `evidence_sources` 来源表

### 说明
管理采集来源的基础信息和权威等级。

### 字段
- `id` bigint / varchar PK
- `name` varchar(255) NOT NULL
- `type` varchar(50) NOT NULL
- `base_url` varchar(500) NOT NULL
- `authority_level` int NOT NULL
- `enabled` boolean default true
- `notes` text
- `created_at` datetime
- `updated_at` datetime

### 索引建议
- `idx_evidence_sources_type(type)`
- `idx_evidence_sources_enabled(enabled)`

---

## 4.3 `evidences` 证据表

### 说明
一条事实可关联多个证据记录。

### 字段
- `id` bigint / varchar PK
- `fact_id` FK -> facts.id
- `source_id` FK -> evidence_sources.id
- `url` varchar(1000) NOT NULL
- `source_title` varchar(255)
- `excerpt` text
- `snapshot_url` varchar(1000)
- `captured_at` datetime
- `reliability_score` decimal(5,2)
- `is_conflict` boolean default false
- `raw_payload` json
- `created_at` datetime
- `updated_at` datetime

### 索引建议
- `idx_evidences_fact_id(fact_id)`
- `idx_evidences_source_id(source_id)`
- `idx_evidences_conflict(is_conflict)`

---

## 4.4 `review_tasks` 审核任务表

### 说明
审核流程的主工作单元。

### 字段
- `id` bigint / varchar PK
- `fact_id` FK -> facts.id
- `assigned_to` varchar(100)
- `status` varchar(50) NOT NULL
- `decision` varchar(50)
- `decision_note` text
- `created_at` datetime
- `updated_at` datetime
- `resolved_at` datetime nullable

### 索引建议
- `idx_review_tasks_fact_id(fact_id)`
- `idx_review_tasks_status(status)`
- `idx_review_tasks_assigned_to(assigned_to)`

---

## 4.5 `publication_records` 发布记录表

### 说明
记录审核通过后的发布行为。真实可回滚内容必须落在 `publication_snapshots`，本表负责记录谁在什么时间把哪个事实发布到了哪个批次。

### 字段
- `id` bigint / varchar PK
- `fact_id` FK -> facts.id
- `published_version` int NOT NULL
- `publish_status` varchar(50) NOT NULL
- `publication_batch_id` varchar(100)
- `snapshot_id` bigint nullable
- `published_at` datetime
- `published_by` varchar(100)
- `publish_note` text
- `approval_record_id` bigint nullable
- `created_at` datetime
- `updated_at` datetime

### 索引建议
- `idx_publication_records_fact_id(fact_id)`
- `idx_publication_records_published_at(published_at)`
- `idx_publication_records_status(publish_status)`
- `idx_publication_records_batch(publication_batch_id)`

---

## 4.6 `publication_snapshots` 发布快照表

### 说明
保存某个发布批次中前台实际读取的不可变 JSON 快照。回滚不是修改历史记录，而是把目标批次重新切换为当前有效快照。

### 字段
- `id` bigint / varchar PK
- `publication_batch_id` varchar(100) NOT NULL
- `entity_type` varchar(50) NOT NULL
- `entity_id` varchar(100) NOT NULL
- `snapshot_json` json NOT NULL
- `snapshot_hash` varchar(128) NOT NULL
- `source_fact_id` FK -> facts.id nullable
- `source_version` int nullable
- `is_current` boolean default false
- `created_at` datetime
- `updated_at` datetime

### 索引与约束建议
- `idx_publication_snapshots_batch(publication_batch_id)`
- `idx_publication_snapshots_entity(entity_type, entity_id)`
- `idx_publication_snapshots_hash(snapshot_hash)`
- `idx_publication_snapshots_current(is_current)`
- `uk_publication_snapshots_batch_entity(publication_batch_id, entity_type, entity_id)`

### 开发约束
- 前台公共接口只允许读取 `is_current = true` 的快照或由当前批次派生的发布态投影。
- 同一发布批次内，同一实体只能有一份快照。
- 回滚前必须校验目标批次关键实体快照完整性。
- 快照内容生成后不得原地修改，如需修正必须创建新的发布批次。

---

## 5. 球员画像与对比分析表

## 5.1 `player_profiles` 球员画像表

### 说明
球员能力维度与战术角色标签。

### 字段
- `id` bigint / varchar PK
- `player_id` FK -> players.id
- `speed` decimal(5,2)
- `strength` decimal(5,2)
- `passing` decimal(5,2)
- `shooting` decimal(5,2)
- `defending` decimal(5,2)
- `aerial` decimal(5,2)
- `dribbling` decimal(5,2)
- `vision` decimal(5,2)
- `positioning` decimal(5,2)
- `tactical_fit` decimal(5,2)
- `role_tags` json
- `impact_type` varchar(100)
- `template_code` varchar(100)
- `created_at` datetime
- `updated_at` datetime

### 索引建议
- `idx_player_profiles_player_id(player_id)`
- `idx_player_profiles_template_code(template_code)`

---

## 5.2 `position_templates` 位置模板表

### 说明
定义不同位置所使用的能力维度和权重。

### 字段
- `id` bigint / varchar PK
- `position_code` varchar(100) NOT NULL
- `template_name` varchar(255)
- `weight_config` json NOT NULL
- `description` text
- `enabled` boolean default true
- `created_at` datetime
- `updated_at` datetime

### 索引建议
- `idx_position_templates_position_code(position_code)`
- `idx_position_templates_enabled(enabled)`

---

## 5.3 `comparison_reports` 对比报告表

### 说明
存储球队对位、球员对比、替补对比的结果。

### 字段
- `id` bigint / varchar PK
- `competition_id` FK -> competitions.id nullable
- `left_team_id` FK -> teams.id nullable
- `right_team_id` FK -> teams.id nullable
- `position` varchar(100)
- `left_player_id` FK -> players.id nullable
- `right_player_id` FK -> players.id nullable
- `left_score` decimal(5,2)
- `right_score` decimal(5,2)
- `conclusion` varchar(500)
- `detail_payload` json
- `generated_at` datetime
- `created_at` datetime
- `updated_at` datetime

### 索引建议
- `idx_comparison_reports_competition_id(competition_id)`
- `idx_comparison_reports_teams(left_team_id, right_team_id)`
- `idx_comparison_reports_position(position)`
- `idx_comparison_reports_generated_at(generated_at)`

---

## 6. 运营与系统配置表

## 6.1 `system_rules` 规则表

### 说明
保存冲突规则、评分规则、发布规则等配置。

### 字段
- `id` bigint / varchar PK
- `rule_code` varchar(100) NOT NULL
- `rule_name` varchar(255)
- `rule_type` varchar(100)
- `rule_config` json NOT NULL
- `enabled` boolean default true
- `created_at` datetime
- `updated_at` datetime

---

## 6.2 `sync_jobs` 同步任务表

### 说明
记录采集与同步任务执行情况，支持幂等、重试、死信和人工重放。

### 字段
- `id` bigint / varchar PK
- `job_code` varchar(100) NOT NULL
- `job_name` varchar(255)
- `job_batch_id` varchar(100) NOT NULL
- `idempotency_key` varchar(128) NOT NULL
- `source_id` FK -> evidence_sources.id nullable
- `source_hash` varchar(128)
- `status` varchar(50)
- `failure_type` varchar(50)
- `retryable` boolean default true
- `dead_letter_reason` text
- `replay_from_batch_id` varchar(100) nullable
- `started_at` datetime
- `finished_at` datetime nullable
- `error_message` text
- `retry_count` int default 0
- `created_at` datetime
- `updated_at` datetime

### 索引建议
- `idx_sync_jobs_job_code(job_code)`
- `idx_sync_jobs_batch(job_batch_id)`
- `idx_sync_jobs_idempotency(idempotency_key)`
- `idx_sync_jobs_status(status)`
- `idx_sync_jobs_source_id(source_id)`
- `uk_sync_jobs_idempotency(idempotency_key)`

---

## 6.3 `audit_logs` 审计日志表

### 说明
记录后台关键操作，便于追踪和回放。

### 字段
- `id` bigint / varchar PK
- `actor` varchar(100)
- `role_code` varchar(50)
- `action` varchar(100)
- `target_type` varchar(100)
- `target_id` varchar(100)
- `request_id` varchar(100)
- `trace_id` varchar(100)
- `ip_address` varchar(100)
- `user_agent` varchar(500)
- `result_code` varchar(50)
- `result_message` varchar(500)
- `before_data` json
- `after_data` json
- `created_at` datetime

### 索引建议
- `idx_audit_logs_actor(actor)`
- `idx_audit_logs_target(target_type, target_id)`
- `idx_audit_logs_request(request_id, trace_id)`
- `idx_audit_logs_created_at(created_at)`

---

## 7. 表之间关系说明

### 7.1 赛事维度
- 一个 `competition` 下有多个 `team`
- 一个 `competition` 下有多个 `match`
- 一个 `competition` 下有多个 `schedule_item`

### 7.2 球队维度
- 一个 `team` 下有多个 `team_player`
- 一个 `team` 下可关联多个 `match`（主客场关系）

### 7.3 球员维度
- 一个 `player` 可对应一个或多个 `team_player`
- 一个 `player` 可拥有一个或多个 `fact`
- 一个 `player` 可拥有一个 `player_profile`

### 7.4 事实维度
- 一个 `fact` 对应多个 `evidence`
- 一个 `fact` 对应一个或多个 `review_task`
- 一个 `fact` 可对应一个或多个 `publication_record`
- 一个 `publication_record` 可关联一个 `publication_snapshot`
- 一个 `publication_batch_id` 可包含多个 `publication_snapshot`

### 7.5 分析维度
- 一个 `player` 可有多个 `comparison_report` 参与
- 一个 `competition` 可对应多个 `comparison_report`

---

## 8. 推荐的索引与性能策略

1. 高频查询字段必须建索引
   - 球员姓名
   - 球队名称
   - 赛事类型/赛季
   - 审核状态
   - 发布状态

2. 证据和原始 payload 建议分离存储
   - 结构化字段可查询
   - 原文与快照单独处理，避免主表过重

3. 对比报告可缓存
   - 球员对比和球队对比结果可按需预生成

4. 历史版本可归档
   - 避免主表膨胀过快

---

## 9. 推荐的字段类型建议

- 文本说明优先 `text`
- 状态字段优先 `varchar` 枚举码或字典码
- 数值能力评分建议 `decimal(5,2)`
- JSON 配置字段用于动态模板和扩展属性
- URL 字段建议 `varchar(1000)`

---

## 10. 设计约束

1. 不要把证据字段冗余塞进业务主表
2. 不要把球员能力维度硬编码成固定列组合外的复杂结构
3. 不要让前台依赖待审事实
4. 不要让赛事结构写死成世界杯专用

---

## 11. 后续建议

本数据库设计已经具备进入工程化落地的基础。下一步应继续输出或生成：
- Flyway / Liquibase 正式迁移脚本
- 后端 ORM Entity 与 Repository
- 状态枚举与字典初始化数据
- 发布快照、同步任务、审批记录的集成测试数据

---

## 12. 总结

这套表结构的核心思想是：

- 以赛事为顶层容器
- 以球队和球员为核心对象
- 以事实和证据为数据治理中枢
- 以审核和发布为数据上线控制点
- 以画像和对比报告为前台分析能力的支撑

这样既能服务 2026 世界杯，也能自然扩展到欧冠、亚洲杯、女足世界杯等后续赛事。
