# 赛事数据库平台：SQL DDL 建表脚本（MySQL 8.0 基线）

**版本**：v1.0  
**依赖文档**：
- `2026-06-11-sports-database-platform-prd.md`
- `2026-06-11-sports-database-platform-database-schema.md`
- `2026-06-11-sports-database-platform-publish-snapshot.md`
- `2026-06-11-sports-database-platform-fact-model.md`
- `2026-06-11-sports-database-platform-sync-jobs-design.md`
- `2026-06-11-sports-database-platform-security-observability.md`

**用途**：为 v1.0 后端与数据库初始化提供 MySQL 8.0 表结构基线。正式工程应基于本文档拆分为 Flyway 迁移脚本。

---

## 1. 说明

本文件是 v1.0 建库基线的权威结构来源。落地时应拆分为 `V1__baseline_schema.sql`、`V2__seed_dictionaries.sql` 等 Flyway 脚本，并在工程内执行验证。

拆分规则：
- `V1__baseline_schema.sql` 只包含 v1.0 核心闭环表：赛事、球队、球员、赛程、事实、证据、审核、发布快照、采集任务、审计、审批、基础球员画像和高频投影表。
- `V2__seed_dictionaries.sql` 包含状态字典、角色、权限、来源类型、赛事样例数据。
- `V3__analysis_reserved_schema.sql` 才包含 v1.1 预留分析表，例如 `position_templates`、`comparison_reports`。这些表不作为 v1.0 业务验收前置条件。

---

## 2. 通用约定

- 以下脚本以 MySQL 8.0 为首期冻结目标。
- 如未来切换 PostgreSQL，需单独输出 PostgreSQL 迁移脚本，不在 v1.0 混用两套语法。
- 所有表均建议包含：
  - `id`
  - `created_at`
  - `updated_at`
  - 可选 `deleted_at`
- 所有外键可按部署策略决定是否物理外键约束；若以高吞吐为先，可只保留逻辑外键和索引。
- 生产脚本必须补充主键生成策略，建议使用雪花 ID、数据库自增或应用侧 ID 生成器三选一，不允许不同表混用。
- `status`、`review_state`、`publish_state` 等状态字段必须在后端枚举与初始化字典中双重约束。

---

## 3. 核心主数据表

```sql
CREATE TABLE competitions (
  id BIGINT PRIMARY KEY,
  name VARCHAR(255) NOT NULL,
  type VARCHAR(50) NOT NULL,
  season VARCHAR(50) NOT NULL,
  host_region VARCHAR(255),
  status VARCHAR(50) NOT NULL,
  stage_config JSON,
  description TEXT,
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL,
  deleted_at DATETIME NULL,
  INDEX idx_competitions_type_season (type, season),
  INDEX idx_competitions_status (status)
);

CREATE TABLE teams (
  id BIGINT PRIMARY KEY,
  competition_id BIGINT NOT NULL,
  name VARCHAR(255) NOT NULL,
  country VARCHAR(255),
  flag_url VARCHAR(500),
  coach_name VARCHAR(255),
  formation VARCHAR(50),
  group_name VARCHAR(50),
  status VARCHAR(50),
  publish_status VARCHAR(50),
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL,
  deleted_at DATETIME NULL,
  INDEX idx_teams_competition_id (competition_id),
  INDEX idx_teams_country (country),
  INDEX idx_teams_publish_status (publish_status)
);

CREATE TABLE players (
  id BIGINT PRIMARY KEY,
  name VARCHAR(255) NOT NULL,
  avatar_url VARCHAR(500),
  poster_url VARCHAR(500),
  country VARCHAR(255),
  position VARCHAR(100),
  age INT,
  height_cm DECIMAL(5,2),
  weight_kg DECIMAL(5,2),
  current_club VARCHAR(255),
  national_team VARCHAR(255),
  market_value DECIMAL(18,2),
  market_value_currency VARCHAR(20),
  honors JSON,
  career_history JSON,
  injury_status VARCHAR(50),
  suspension_status VARCHAR(50),
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL,
  deleted_at DATETIME NULL,
  INDEX idx_players_name (name),
  INDEX idx_players_country (country),
  INDEX idx_players_position (position),
  INDEX idx_players_current_club (current_club)
);

CREATE TABLE team_players (
  id BIGINT PRIMARY KEY,
  team_id BIGINT NOT NULL,
  player_id BIGINT NOT NULL,
  competition_id BIGINT NOT NULL,
  squad_role VARCHAR(50) NOT NULL,
  shirt_number VARCHAR(20),
  is_starting BOOLEAN DEFAULT FALSE,
  position_override VARCHAR(100),
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL,
  INDEX idx_team_players_team_id (team_id),
  INDEX idx_team_players_player_id (player_id),
  INDEX idx_team_players_competition_id (competition_id),
  INDEX idx_team_players_role (squad_role)
);

CREATE TABLE matches (
  id BIGINT PRIMARY KEY,
  competition_id BIGINT NOT NULL,
  stage_name VARCHAR(100),
  matchday VARCHAR(50),
  home_team_id BIGINT NOT NULL,
  away_team_id BIGINT NOT NULL,
  match_time DATETIME,
  venue VARCHAR(255),
  home_score INT NULL,
  away_score INT NULL,
  status VARCHAR(50),
  key_events JSON,
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL,
  deleted_at DATETIME NULL,
  INDEX idx_matches_competition_id (competition_id),
  INDEX idx_matches_match_time (match_time),
  INDEX idx_matches_teams (home_team_id, away_team_id),
  INDEX idx_matches_status (status)
);

CREATE TABLE schedule_items (
  id BIGINT PRIMARY KEY,
  competition_id BIGINT NOT NULL,
  team_id BIGINT NULL,
  match_id BIGINT NULL,
  title VARCHAR(255),
  scheduled_time DATETIME,
  stage_name VARCHAR(100),
  status VARCHAR(50),
  source_note VARCHAR(500),
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL,
  INDEX idx_schedule_items_competition_id (competition_id),
  INDEX idx_schedule_items_scheduled_time (scheduled_time)
);
```

---

## 4. 事实、证据、审核、发布表

```sql
CREATE TABLE facts (
  id BIGINT PRIMARY KEY,
  entity_type VARCHAR(50) NOT NULL,
  entity_id VARCHAR(100) NOT NULL,
  fact_key VARCHAR(100) NOT NULL,
  value_type VARCHAR(50) NOT NULL,
  value_json JSON NOT NULL,
  effective_at DATETIME NULL,
  source_hash VARCHAR(128),
  version_parent_id BIGINT NULL,
  confidence DECIMAL(5,2),
  review_state VARCHAR(50) NOT NULL,
  publish_state VARCHAR(50) NOT NULL,
  current_version INT DEFAULT 1,
  summary VARCHAR(500),
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL,
  deleted_at DATETIME NULL,
  INDEX idx_facts_entity (entity_type, entity_id),
  INDEX idx_facts_fact_key (fact_key),
  INDEX idx_facts_review_state (review_state),
  INDEX idx_facts_publish_state (publish_state),
  INDEX idx_facts_source_hash (source_hash),
  UNIQUE KEY uk_facts_entity_key_hash_version (entity_type, entity_id, fact_key, source_hash, current_version)
);

CREATE TABLE evidence_sources (
  id BIGINT PRIMARY KEY,
  name VARCHAR(255) NOT NULL,
  type VARCHAR(50) NOT NULL,
  base_url VARCHAR(500) NOT NULL,
  authority_level INT NOT NULL,
  enabled BOOLEAN DEFAULT TRUE,
  notes TEXT,
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL,
  INDEX idx_evidence_sources_type (type),
  INDEX idx_evidence_sources_enabled (enabled)
);

CREATE TABLE evidences (
  id BIGINT PRIMARY KEY,
  fact_id BIGINT NOT NULL,
  source_id BIGINT NOT NULL,
  url VARCHAR(1000) NOT NULL,
  source_title VARCHAR(255),
  excerpt TEXT,
  snapshot_url VARCHAR(1000),
  captured_at DATETIME,
  reliability_score DECIMAL(5,2),
  is_conflict BOOLEAN DEFAULT FALSE,
  raw_payload JSON,
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL,
  INDEX idx_evidences_fact_id (fact_id),
  INDEX idx_evidences_source_id (source_id),
  INDEX idx_evidences_conflict (is_conflict)
);

CREATE TABLE review_tasks (
  id BIGINT PRIMARY KEY,
  fact_id BIGINT NOT NULL,
  assigned_to VARCHAR(100),
  status VARCHAR(50) NOT NULL,
  decision VARCHAR(50),
  decision_note TEXT,
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL,
  resolved_at DATETIME NULL,
  INDEX idx_review_tasks_fact_id (fact_id),
  INDEX idx_review_tasks_status (status),
  INDEX idx_review_tasks_assigned_to (assigned_to)
);

CREATE TABLE publication_snapshots (
  id BIGINT PRIMARY KEY,
  publication_batch_id VARCHAR(100) NOT NULL,
  entity_type VARCHAR(50) NOT NULL,
  entity_id VARCHAR(100) NOT NULL,
  snapshot_json JSON NOT NULL,
  snapshot_hash VARCHAR(128) NOT NULL,
  source_fact_id BIGINT NULL,
  source_version INT NULL,
  is_current BOOLEAN DEFAULT FALSE,
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL,
  INDEX idx_publication_snapshots_batch (publication_batch_id),
  INDEX idx_publication_snapshots_entity (entity_type, entity_id),
  INDEX idx_publication_snapshots_hash (snapshot_hash),
  INDEX idx_publication_snapshots_current (is_current),
  UNIQUE KEY uk_publication_snapshots_batch_entity (publication_batch_id, entity_type, entity_id)
);

CREATE TABLE publication_records (
  id BIGINT PRIMARY KEY,
  fact_id BIGINT NOT NULL,
  published_version INT NOT NULL,
  publish_status VARCHAR(50) NOT NULL,
  publication_batch_id VARCHAR(100),
  snapshot_id BIGINT NULL,
  published_at DATETIME,
  published_by VARCHAR(100),
  publish_note TEXT,
  approval_record_id BIGINT NULL,
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL,
  INDEX idx_publication_records_fact_id (fact_id),
  INDEX idx_publication_records_published_at (published_at),
  INDEX idx_publication_records_status (publish_status),
  INDEX idx_publication_records_batch (publication_batch_id)
);
```

---

## 5. 画像与分析表

`player_profiles` 属于 v1.0 基础球员画像；`position_templates` 和 `comparison_reports` 属于 v1.1 预留分析能力，正式落地时应放入独立 Flyway 迁移，不进入 v1.0 基线脚本。

```sql
CREATE TABLE player_profiles (
  id BIGINT PRIMARY KEY,
  player_id BIGINT NOT NULL,
  speed DECIMAL(5,2),
  strength DECIMAL(5,2),
  passing DECIMAL(5,2),
  shooting DECIMAL(5,2),
  defending DECIMAL(5,2),
  aerial DECIMAL(5,2),
  dribbling DECIMAL(5,2),
  vision DECIMAL(5,2),
  positioning DECIMAL(5,2),
  tactical_fit DECIMAL(5,2),
  role_tags JSON,
  impact_type VARCHAR(100),
  template_code VARCHAR(100),
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL,
  INDEX idx_player_profiles_player_id (player_id),
  INDEX idx_player_profiles_template_code (template_code)
);

-- v1.1 reserved. Do not include in V1__baseline_schema.sql.
CREATE TABLE position_templates (
  id BIGINT PRIMARY KEY,
  position_code VARCHAR(100) NOT NULL,
  template_name VARCHAR(255),
  weight_config JSON NOT NULL,
  description TEXT,
  enabled BOOLEAN DEFAULT TRUE,
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL,
  INDEX idx_position_templates_position_code (position_code),
  INDEX idx_position_templates_enabled (enabled)
);

-- v1.1 reserved. Do not include in V1__baseline_schema.sql.
CREATE TABLE comparison_reports (
  id BIGINT PRIMARY KEY,
  competition_id BIGINT NULL,
  left_team_id BIGINT NULL,
  right_team_id BIGINT NULL,
  position VARCHAR(100),
  left_player_id BIGINT NULL,
  right_player_id BIGINT NULL,
  left_score DECIMAL(5,2),
  right_score DECIMAL(5,2),
  conclusion VARCHAR(500),
  detail_payload JSON,
  generated_at DATETIME,
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL,
  INDEX idx_comparison_reports_competition_id (competition_id),
  INDEX idx_comparison_reports_teams (left_team_id, right_team_id),
  INDEX idx_comparison_reports_position (position),
  INDEX idx_comparison_reports_generated_at (generated_at)
);
```

---

## 6. 运营、任务、审计表

```sql
CREATE TABLE system_rules (
  id BIGINT PRIMARY KEY,
  rule_code VARCHAR(100) NOT NULL,
  rule_name VARCHAR(255),
  rule_type VARCHAR(100),
  rule_config JSON NOT NULL,
  enabled BOOLEAN DEFAULT TRUE,
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL
);

CREATE TABLE sync_jobs (
  id BIGINT PRIMARY KEY,
  job_code VARCHAR(100) NOT NULL,
  job_name VARCHAR(255),
  job_batch_id VARCHAR(100) NOT NULL,
  idempotency_key VARCHAR(128) NOT NULL,
  source_id BIGINT NULL,
  source_hash VARCHAR(128),
  status VARCHAR(50),
  failure_type VARCHAR(50),
  retryable BOOLEAN DEFAULT TRUE,
  dead_letter_reason TEXT,
  replay_from_batch_id VARCHAR(100) NULL,
  started_at DATETIME,
  finished_at DATETIME NULL,
  error_message TEXT,
  retry_count INT DEFAULT 0,
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL,
  INDEX idx_sync_jobs_job_code (job_code),
  INDEX idx_sync_jobs_batch (job_batch_id),
  INDEX idx_sync_jobs_idempotency (idempotency_key),
  INDEX idx_sync_jobs_status (status),
  INDEX idx_sync_jobs_source_id (source_id),
  UNIQUE KEY uk_sync_jobs_idempotency (idempotency_key)
);

CREATE TABLE audit_logs (
  id BIGINT PRIMARY KEY,
  actor VARCHAR(100),
  role_code VARCHAR(50),
  action VARCHAR(100),
  target_type VARCHAR(100),
  target_id VARCHAR(100),
  request_id VARCHAR(100),
  trace_id VARCHAR(100),
  ip_address VARCHAR(100),
  user_agent VARCHAR(500),
  result_code VARCHAR(50),
  result_message VARCHAR(500),
  before_data JSON,
  after_data JSON,
  created_at DATETIME NOT NULL,
  INDEX idx_audit_logs_actor (actor),
  INDEX idx_audit_logs_target (target_type, target_id),
  INDEX idx_audit_logs_request (request_id, trace_id),
  INDEX idx_audit_logs_created_at (created_at)
);
```

---

## 7. 审批与权限扩展表

```sql
CREATE TABLE approvals (
  id BIGINT PRIMARY KEY,
  approval_type VARCHAR(50) NOT NULL,
  target_type VARCHAR(100) NOT NULL,
  target_id VARCHAR(100) NOT NULL,
  requested_by VARCHAR(100) NOT NULL,
  approved_by VARCHAR(100) NULL,
  status VARCHAR(50) NOT NULL,
  decision_note TEXT,
  requested_at DATETIME NOT NULL,
  decided_at DATETIME NULL,
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL,
  INDEX idx_approvals_target (target_type, target_id),
  INDEX idx_approvals_status (status),
  INDEX idx_approvals_requested_by (requested_by)
);
```

---

## 8. 投影表建议（可选）

```sql
CREATE TABLE player_current_club_projection (
  id BIGINT PRIMARY KEY,
  player_id BIGINT NOT NULL,
  current_club VARCHAR(255) NOT NULL,
  effective_at DATETIME NULL,
  fact_id BIGINT NOT NULL,
  published_version INT NOT NULL,
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL,
  INDEX idx_player_current_club_projection_player_id (player_id)
);

CREATE TABLE player_market_value_projection (
  id BIGINT PRIMARY KEY,
  player_id BIGINT NOT NULL,
  market_value DECIMAL(18,2) NOT NULL,
  currency VARCHAR(20) NOT NULL,
  effective_at DATETIME NULL,
  fact_id BIGINT NOT NULL,
  published_version INT NOT NULL,
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL,
  INDEX idx_player_market_value_projection_player_id (player_id)
);

CREATE TABLE team_squad_projection (
  id BIGINT PRIMARY KEY,
  team_id BIGINT NOT NULL,
  competition_id BIGINT NOT NULL,
  player_id BIGINT NOT NULL,
  squad_role VARCHAR(50) NOT NULL,
  is_starting BOOLEAN DEFAULT FALSE,
  fact_id BIGINT NOT NULL,
  published_version INT NOT NULL,
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL,
  INDEX idx_team_squad_projection_team_id (team_id),
  INDEX idx_team_squad_projection_competition_id (competition_id)
);

CREATE TABLE match_schedule_projection (
  id BIGINT PRIMARY KEY,
  match_id BIGINT NOT NULL,
  scheduled_time DATETIME NULL,
  stage_name VARCHAR(100),
  status VARCHAR(50),
  fact_id BIGINT NOT NULL,
  published_version INT NOT NULL,
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL,
  INDEX idx_match_schedule_projection_match_id (match_id)
);
```

---

## 9. 约束建议

- 建议在应用层负责跨表事务编排。
- 发布批次、快照、审批记录需保持一致性。
- 对于事实、证据、审核、发布链路，建议使用事务 + 事件最终一致。
- 若后续采用 PostgreSQL，可考虑将 `json` 升级为 `jsonb`，并在部分字段上加 GIN 索引。

---

## 10. 下一步建议

1. 拆分为正式 Flyway 迁移脚本。
2. 基于迁移脚本生成 ORM Entity。
3. 生成状态字典、角色、权限、来源类型等初始化种子数据。
4. 为发布快照、同步幂等、审批、审计补充集成测试数据。

---

## 11. 总结

这份 MySQL 8.0 DDL 基线已经包含：
- 主数据表
- 事实与证据表
- 发布快照与发布记录表
- 结构化画像与对比表
- 采集任务补偿表
- 审计日志表
- 审批扩展表
- 可选投影表

后续工程实现可直接据此落库。
