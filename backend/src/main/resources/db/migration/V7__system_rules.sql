CREATE TABLE system_rules (
  id BIGINT PRIMARY KEY,
  rule_code VARCHAR(100) NOT NULL,
  rule_name VARCHAR(255) NOT NULL,
  rule_type VARCHAR(100) NOT NULL,
  rule_config JSON NOT NULL,
  version INT DEFAULT 1,
  enabled BOOLEAN DEFAULT TRUE,
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL,
  UNIQUE KEY uk_system_rules_code (rule_code),
  INDEX idx_system_rules_type (rule_type),
  INDEX idx_system_rules_enabled (enabled)
);

INSERT INTO permissions (id, permission_code, permission_name, resource_type, action, created_at, updated_at) VALUES
(13, 'rule:read', 'Read rules', 'rule', 'read', NOW(), NOW()),
(14, 'rule:write', 'Write rules', 'rule', 'write', NOW(), NOW());

INSERT INTO role_permissions (id, role_id, permission_id, created_at) VALUES
(2013, 1, 13, NOW()),
(2014, 1, 14, NOW());
