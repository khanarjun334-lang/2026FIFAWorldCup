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
  coach_name VARCHAR(255),
  formation VARCHAR(50),
  status VARCHAR(50),
  publish_status VARCHAR(50),
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL,
  deleted_at DATETIME NULL,
  INDEX idx_teams_competition_id (competition_id),
  INDEX idx_teams_publish_status (publish_status)
);

CREATE TABLE players (
  id BIGINT PRIMARY KEY,
  name VARCHAR(255) NOT NULL,
  country VARCHAR(255),
  position VARCHAR(100),
  current_club VARCHAR(255),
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
  INDEX idx_players_position (position)
);

CREATE TABLE team_players (
  id BIGINT PRIMARY KEY,
  team_id BIGINT NOT NULL,
  player_id BIGINT NOT NULL,
  competition_id BIGINT NOT NULL,
  shirt_number INT,
  role_type VARCHAR(50),
  position VARCHAR(100),
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL,
  UNIQUE KEY uk_team_players_team_player_competition (team_id, player_id, competition_id),
  INDEX idx_team_players_team_id (team_id),
  INDEX idx_team_players_player_id (player_id)
);

CREATE TABLE matches (
  id BIGINT PRIMARY KEY,
  competition_id BIGINT NOT NULL,
  home_team_id BIGINT NOT NULL,
  away_team_id BIGINT NOT NULL,
  match_time DATETIME NOT NULL,
  venue VARCHAR(255),
  stage_name VARCHAR(100),
  status VARCHAR(50),
  score VARCHAR(50),
  key_events JSON,
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL,
  INDEX idx_matches_competition_id (competition_id),
  INDEX idx_matches_match_time (match_time),
  INDEX idx_matches_status (status)
);

CREATE TABLE schedule_items (
  id BIGINT PRIMARY KEY,
  competition_id BIGINT NOT NULL,
  match_id BIGINT NULL,
  title VARCHAR(255) NOT NULL,
  scheduled_time DATETIME NOT NULL,
  status VARCHAR(50),
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL,
  INDEX idx_schedule_items_competition_id (competition_id),
  INDEX idx_schedule_items_scheduled_time (scheduled_time)
);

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

CREATE TABLE sync_jobs (
  id BIGINT PRIMARY KEY,
  job_code VARCHAR(100) NOT NULL,
  job_batch_id VARCHAR(100) NOT NULL,
  idempotency_key VARCHAR(128) NOT NULL,
  source_id BIGINT NULL,
  source_hash VARCHAR(128),
  status VARCHAR(50),
  retry_count INT DEFAULT 0,
  max_retry_count INT DEFAULT 3,
  failure_type VARCHAR(100),
  retryable BOOLEAN DEFAULT TRUE,
  dead_letter_reason TEXT,
  replay_from_batch_id VARCHAR(100),
  raw_payload JSON,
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
  actor VARCHAR(100) NOT NULL,
  action VARCHAR(100) NOT NULL,
  target_type VARCHAR(100),
  target_id VARCHAR(100),
  request_id VARCHAR(100),
  trace_id VARCHAR(100),
  ip_address VARCHAR(100),
  user_agent VARCHAR(500),
  before_data JSON,
  after_data JSON,
  result VARCHAR(50),
  created_at DATETIME NOT NULL,
  INDEX idx_audit_logs_actor (actor),
  INDEX idx_audit_logs_target (target_type, target_id),
  INDEX idx_audit_logs_request (request_id, trace_id),
  INDEX idx_audit_logs_created_at (created_at)
);

CREATE TABLE approvals (
  id BIGINT PRIMARY KEY,
  approval_type VARCHAR(50) NOT NULL,
  target_type VARCHAR(100) NOT NULL,
  target_id VARCHAR(100) NOT NULL,
  requested_by VARCHAR(100) NOT NULL,
  approved_by VARCHAR(100),
  status VARCHAR(50) NOT NULL,
  reason TEXT,
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL,
  resolved_at DATETIME NULL,
  INDEX idx_approvals_target (target_type, target_id),
  INDEX idx_approvals_status (status),
  INDEX idx_approvals_requested_by (requested_by)
);

CREATE TABLE player_current_club_projection (
  id BIGINT PRIMARY KEY,
  player_id BIGINT NOT NULL,
  current_club VARCHAR(255) NOT NULL,
  source_fact_id BIGINT NOT NULL,
  updated_at DATETIME NOT NULL,
  UNIQUE KEY uk_player_current_club_projection_player (player_id)
);

CREATE TABLE player_market_value_projection (
  id BIGINT PRIMARY KEY,
  player_id BIGINT NOT NULL,
  market_value DECIMAL(18,2) NOT NULL,
  currency VARCHAR(20) NOT NULL,
  source_fact_id BIGINT NOT NULL,
  updated_at DATETIME NOT NULL,
  UNIQUE KEY uk_player_market_value_projection_player (player_id)
);

CREATE TABLE team_squad_projection (
  id BIGINT PRIMARY KEY,
  team_id BIGINT NOT NULL,
  player_id BIGINT NOT NULL,
  competition_id BIGINT NOT NULL,
  role_type VARCHAR(50),
  position VARCHAR(100),
  source_fact_id BIGINT NOT NULL,
  updated_at DATETIME NOT NULL,
  UNIQUE KEY uk_team_squad_projection_team_player (team_id, player_id, competition_id)
);

CREATE TABLE match_schedule_projection (
  id BIGINT PRIMARY KEY,
  match_id BIGINT NOT NULL,
  competition_id BIGINT NOT NULL,
  scheduled_time DATETIME NOT NULL,
  venue VARCHAR(255),
  status VARCHAR(50),
  source_fact_id BIGINT NOT NULL,
  updated_at DATETIME NOT NULL,
  UNIQUE KEY uk_match_schedule_projection_match (match_id)
);
