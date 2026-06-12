CREATE TABLE dictionaries (
  id BIGINT PRIMARY KEY,
  dict_type VARCHAR(100) NOT NULL,
  dict_key VARCHAR(100) NOT NULL,
  dict_value VARCHAR(255) NOT NULL,
  sort_order INT DEFAULT 0,
  enabled BOOLEAN DEFAULT TRUE,
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL,
  UNIQUE KEY uk_dictionaries_type_key (dict_type, dict_key)
);

CREATE TABLE roles (
  id BIGINT PRIMARY KEY,
  role_code VARCHAR(100) NOT NULL,
  role_name VARCHAR(255) NOT NULL,
  description VARCHAR(500),
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL,
  UNIQUE KEY uk_roles_code (role_code)
);

CREATE TABLE permissions (
  id BIGINT PRIMARY KEY,
  permission_code VARCHAR(100) NOT NULL,
  permission_name VARCHAR(255) NOT NULL,
  resource_type VARCHAR(100) NOT NULL,
  action VARCHAR(100) NOT NULL,
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL,
  UNIQUE KEY uk_permissions_code (permission_code)
);

INSERT INTO dictionaries (id, dict_type, dict_key, dict_value, sort_order, enabled, created_at, updated_at) VALUES
(1, 'competition_status', 'ACTIVE', 'Active', 1, TRUE, NOW(), NOW()),
(2, 'competition_status', 'DRAFT', 'Draft', 2, TRUE, NOW(), NOW()),
(3, 'publish_state', 'DRAFT', 'Draft', 1, TRUE, NOW(), NOW()),
(4, 'publish_state', 'PUBLISHED', 'Published', 2, TRUE, NOW(), NOW()),
(5, 'review_state', 'PENDING', 'Pending Review', 1, TRUE, NOW(), NOW()),
(6, 'review_state', 'APPROVED', 'Approved', 2, TRUE, NOW(), NOW()),
(7, 'review_state', 'REJECTED', 'Rejected', 3, TRUE, NOW(), NOW()),
(8, 'source_type', 'OFFICIAL', 'Official Source', 1, TRUE, NOW(), NOW()),
(9, 'source_type', 'MEDIA', 'Trusted Media', 2, TRUE, NOW(), NOW()),
(10, 'source_type', 'DATABASE', 'Sports Database', 3, TRUE, NOW(), NOW());

INSERT INTO roles (id, role_code, role_name, description, created_at, updated_at) VALUES
(1, 'SUPER_ADMIN', 'Super Admin', 'Full system administration.', NOW(), NOW()),
(2, 'OPS_ADMIN', 'Operations Admin', 'Data operations and publishing.', NOW(), NOW()),
(3, 'REVIEWER', 'Reviewer', 'Fact review and conflict handling.', NOW(), NOW()),
(4, 'DATA_STEWARD', 'Data Steward', 'Source, evidence, and entity maintenance.', NOW(), NOW()),
(5, 'READONLY_AUDITOR', 'Readonly Auditor', 'Audit and report viewing.', NOW(), NOW());

INSERT INTO permissions (id, permission_code, permission_name, resource_type, action, created_at, updated_at) VALUES
(1, 'competition:read', 'Read competitions', 'competition', 'read', NOW(), NOW()),
(2, 'competition:write', 'Write competitions', 'competition', 'write', NOW(), NOW()),
(3, 'fact:review', 'Review facts', 'fact', 'review', NOW(), NOW()),
(4, 'publication:publish', 'Publish facts', 'publication', 'publish', NOW(), NOW()),
(5, 'publication:rollback', 'Rollback publication', 'publication', 'rollback', NOW(), NOW()),
(6, 'audit:read', 'Read audit logs', 'audit', 'read', NOW(), NOW());

INSERT INTO competitions (id, name, type, season, host_region, status, stage_config, description, created_at, updated_at, deleted_at) VALUES
(1, '2026 FIFA World Cup', 'WORLD_CUP', '2026', 'USA/CAN/MEX', 'ACTIVE', JSON_ARRAY(), 'Initial sample competition for local development.', NOW(), NOW(), NULL);
