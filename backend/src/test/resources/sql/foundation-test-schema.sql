DROP TABLE IF EXISTS admin_access_tokens;
DROP TABLE IF EXISTS audit_logs;
DROP TABLE IF EXISTS approvals;
DROP TABLE IF EXISTS system_rules;
DROP TABLE IF EXISTS publication_records;
DROP TABLE IF EXISTS publication_snapshots;
DROP TABLE IF EXISTS review_tasks;
DROP TABLE IF EXISTS evidences;
DROP TABLE IF EXISTS facts;
DROP TABLE IF EXISTS sync_jobs;
DROP TABLE IF EXISTS evidence_sources;
DROP TABLE IF EXISTS role_permissions;
DROP TABLE IF EXISTS admin_user_roles;
DROP TABLE IF EXISTS admin_users;
DROP TABLE IF EXISTS permissions;
DROP TABLE IF EXISTS roles;
DROP TABLE IF EXISTS competitions;
DROP TABLE IF EXISTS dictionaries;

CREATE TABLE dictionaries (
  id BIGINT PRIMARY KEY,
  dict_type VARCHAR(100) NOT NULL,
  dict_key VARCHAR(100) NOT NULL,
  dict_value VARCHAR(255) NOT NULL,
  sort_order INT DEFAULT 0,
  enabled BOOLEAN DEFAULT TRUE,
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL
);

CREATE TABLE competitions (
  id BIGINT PRIMARY KEY,
  name VARCHAR(255) NOT NULL,
  type VARCHAR(50) NOT NULL,
  season VARCHAR(50) NOT NULL,
  host_region VARCHAR(255),
  status VARCHAR(50) NOT NULL,
  stage_config VARCHAR(4000),
  description VARCHAR(4000),
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL,
  deleted_at DATETIME NULL
);

CREATE TABLE roles (
  id BIGINT PRIMARY KEY,
  role_code VARCHAR(100) NOT NULL,
  role_name VARCHAR(255) NOT NULL,
  description VARCHAR(500),
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL
);

CREATE TABLE permissions (
  id BIGINT PRIMARY KEY,
  permission_code VARCHAR(100) NOT NULL,
  permission_name VARCHAR(255) NOT NULL,
  resource_type VARCHAR(100) NOT NULL,
  action VARCHAR(100) NOT NULL,
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL
);

CREATE TABLE admin_users (
  id BIGINT PRIMARY KEY,
  username VARCHAR(100) NOT NULL,
  display_name VARCHAR(255) NOT NULL,
  password_hash VARCHAR(255) NOT NULL,
  enabled BOOLEAN DEFAULT TRUE,
  last_login_at DATETIME NULL,
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL
);

CREATE TABLE admin_user_roles (
  id BIGINT PRIMARY KEY,
  user_id BIGINT NOT NULL,
  role_id BIGINT NOT NULL,
  created_at DATETIME NOT NULL
);

CREATE TABLE role_permissions (
  id BIGINT PRIMARY KEY,
  role_id BIGINT NOT NULL,
  permission_id BIGINT NOT NULL,
  created_at DATETIME NOT NULL
);

CREATE TABLE admin_access_tokens (
  id BIGINT PRIMARY KEY,
  token_hash VARCHAR(128) NOT NULL,
  user_id BIGINT NOT NULL,
  expires_at DATETIME NOT NULL,
  revoked_at DATETIME NULL,
  created_at DATETIME NOT NULL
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
  before_data VARCHAR(4000),
  after_data VARCHAR(4000),
  result VARCHAR(50),
  created_at DATETIME NOT NULL
);

CREATE TABLE evidence_sources (
  id BIGINT PRIMARY KEY,
  name VARCHAR(255) NOT NULL,
  type VARCHAR(50) NOT NULL,
  base_url VARCHAR(500) NOT NULL,
  authority_level INT NOT NULL,
  enabled BOOLEAN DEFAULT TRUE,
  notes VARCHAR(4000),
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL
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
  dead_letter_reason VARCHAR(4000),
  replay_from_batch_id VARCHAR(100),
  raw_payload VARCHAR(4000),
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL
);

CREATE TABLE approvals (
  id BIGINT PRIMARY KEY,
  approval_type VARCHAR(50) NOT NULL,
  target_type VARCHAR(100) NOT NULL,
  target_id VARCHAR(100) NOT NULL,
  requested_by VARCHAR(100) NOT NULL,
  approved_by VARCHAR(100),
  status VARCHAR(50) NOT NULL,
  reason VARCHAR(4000),
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL,
  resolved_at DATETIME NULL
);

CREATE TABLE system_rules (
  id BIGINT PRIMARY KEY,
  rule_code VARCHAR(100) NOT NULL,
  rule_name VARCHAR(255) NOT NULL,
  rule_type VARCHAR(100) NOT NULL,
  rule_config VARCHAR(4000) NOT NULL,
  version INT DEFAULT 1,
  enabled BOOLEAN DEFAULT TRUE,
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL
);

CREATE TABLE facts (
  id BIGINT PRIMARY KEY,
  entity_type VARCHAR(50) NOT NULL,
  entity_id VARCHAR(100) NOT NULL,
  fact_key VARCHAR(100) NOT NULL,
  value_type VARCHAR(50) NOT NULL,
  value_json VARCHAR(4000) NOT NULL,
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
  deleted_at DATETIME NULL
);

CREATE TABLE evidences (
  id BIGINT PRIMARY KEY,
  fact_id BIGINT NOT NULL,
  source_id BIGINT NOT NULL,
  url VARCHAR(1000) NOT NULL,
  source_title VARCHAR(255),
  excerpt VARCHAR(4000),
  snapshot_url VARCHAR(1000),
  captured_at DATETIME,
  reliability_score DECIMAL(5,2),
  is_conflict BOOLEAN DEFAULT FALSE,
  raw_payload VARCHAR(4000),
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL
);

CREATE TABLE review_tasks (
  id BIGINT PRIMARY KEY,
  fact_id BIGINT NOT NULL,
  assigned_to VARCHAR(100),
  status VARCHAR(50) NOT NULL,
  decision VARCHAR(50),
  decision_note VARCHAR(4000),
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL,
  resolved_at DATETIME NULL
);

CREATE TABLE publication_snapshots (
  id BIGINT PRIMARY KEY,
  publication_batch_id VARCHAR(100) NOT NULL,
  entity_type VARCHAR(50) NOT NULL,
  entity_id VARCHAR(100) NOT NULL,
  fact_key VARCHAR(100) NOT NULL,
  snapshot_json VARCHAR(4000) NOT NULL,
  snapshot_hash VARCHAR(128) NOT NULL,
  source_fact_id BIGINT NULL,
  source_version INT NULL,
  is_current BOOLEAN DEFAULT FALSE,
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL,
  CONSTRAINT uk_publication_snapshots_batch_entity_fact UNIQUE (publication_batch_id, entity_type, entity_id, fact_key)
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
  publish_note VARCHAR(4000),
  approval_record_id BIGINT NULL,
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL
);

INSERT INTO dictionaries (id, dict_type, dict_key, dict_value, sort_order, enabled, created_at, updated_at) VALUES
(1, 'competition_status', 'ACTIVE', 'Active', 2, TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(2, 'competition_status', 'DRAFT', 'Draft', 1, TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(3, 'competition_status', 'DISABLED', 'Disabled', 3, FALSE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(4, 'source_type', 'OFFICIAL', 'Official Source', 1, TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(5, 'source_type', 'MEDIA', 'Trusted Media', 2, TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(6, 'source_type', 'DATABASE', 'Sports Database', 3, TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(7, 'publish_state', 'DRAFT', 'Draft', 1, TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(8, 'publish_state', 'PUBLISHED', 'Published', 2, TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(9, 'review_state', 'PENDING', 'Pending Review', 1, TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(10, 'review_state', 'APPROVED', 'Approved', 2, TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(11, 'review_state', 'REJECTED', 'Rejected', 3, TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

INSERT INTO roles (id, role_code, role_name, description, created_at, updated_at) VALUES
(1, 'SUPER_ADMIN', 'Super Admin', 'Full access', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(2, 'VIEWER', 'Viewer', 'Readonly access', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

INSERT INTO permissions (id, permission_code, permission_name, resource_type, action, created_at, updated_at) VALUES
(1, 'competition:read', 'Read competitions', 'competition', 'read', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(2, 'audit:read', 'Read audit logs', 'audit', 'read', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(3, 'source:read', 'Read sources', 'source', 'read', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(4, 'source:write', 'Write sources', 'source', 'write', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(5, 'sync:read', 'Read sync jobs', 'sync', 'read', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(6, 'sync:write', 'Write sync jobs', 'sync', 'write', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(7, 'approval:read', 'Read approvals', 'approval', 'read', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(8, 'approval:write', 'Write approvals', 'approval', 'write', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(9, 'rule:read', 'Read rules', 'rule', 'read', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(10, 'rule:write', 'Write rules', 'rule', 'write', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(11, 'fact:read', 'Read facts', 'fact', 'read', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(12, 'fact:write', 'Write facts', 'fact', 'write', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(13, 'evidence:read', 'Read evidences', 'evidence', 'read', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(14, 'evidence:write', 'Write evidences', 'evidence', 'write', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(15, 'review:read', 'Read review tasks', 'review', 'read', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(16, 'review:write', 'Write review tasks', 'review', 'write', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(17, 'publication:read', 'Read publications', 'publication', 'read', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(18, 'publication:publish', 'Publish facts', 'publication', 'publish', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(19, 'publication:rollback', 'Rollback publication', 'publication', 'rollback', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(22, 'user:read', 'Read admin users', 'user', 'read', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(23, 'role:read', 'Read roles', 'role', 'read', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(24, 'permission:read', 'Read permissions', 'permission', 'read', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(25, 'dictionary:read', 'Read admin dictionaries', 'dictionary', 'read', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP),
(26, 'user:write', 'Write admin users', 'user', 'write', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
