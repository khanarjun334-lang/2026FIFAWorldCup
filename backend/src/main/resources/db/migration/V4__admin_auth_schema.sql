CREATE TABLE admin_users (
  id BIGINT PRIMARY KEY,
  username VARCHAR(100) NOT NULL,
  display_name VARCHAR(255) NOT NULL,
  password_hash VARCHAR(255) NOT NULL,
  enabled BOOLEAN DEFAULT TRUE,
  last_login_at DATETIME NULL,
  created_at DATETIME NOT NULL,
  updated_at DATETIME NOT NULL,
  UNIQUE KEY uk_admin_users_username (username),
  INDEX idx_admin_users_enabled (enabled)
);

CREATE TABLE admin_user_roles (
  id BIGINT PRIMARY KEY,
  user_id BIGINT NOT NULL,
  role_id BIGINT NOT NULL,
  created_at DATETIME NOT NULL,
  UNIQUE KEY uk_admin_user_roles_user_role (user_id, role_id),
  INDEX idx_admin_user_roles_user_id (user_id),
  INDEX idx_admin_user_roles_role_id (role_id)
);

CREATE TABLE role_permissions (
  id BIGINT PRIMARY KEY,
  role_id BIGINT NOT NULL,
  permission_id BIGINT NOT NULL,
  created_at DATETIME NOT NULL,
  UNIQUE KEY uk_role_permissions_role_permission (role_id, permission_id),
  INDEX idx_role_permissions_role_id (role_id),
  INDEX idx_role_permissions_permission_id (permission_id)
);

CREATE TABLE admin_access_tokens (
  id BIGINT PRIMARY KEY,
  token_hash VARCHAR(128) NOT NULL,
  user_id BIGINT NOT NULL,
  expires_at DATETIME NOT NULL,
  revoked_at DATETIME NULL,
  created_at DATETIME NOT NULL,
  UNIQUE KEY uk_admin_access_tokens_hash (token_hash),
  INDEX idx_admin_access_tokens_user_id (user_id),
  INDEX idx_admin_access_tokens_expires_at (expires_at)
);

INSERT INTO admin_users (id, username, display_name, password_hash, enabled, last_login_at, created_at, updated_at) VALUES
(1, 'admin', 'Local Admin', '$2a$10$D35Kh7Hyf4XKMQHWj3P3JuZUYTvvD.EZPz6njbtwptTOnbQlp2aDm', TRUE, NULL, NOW(), NOW());

INSERT INTO admin_user_roles (id, user_id, role_id, created_at) VALUES
(1, 1, 1, NOW());

INSERT INTO role_permissions (id, role_id, permission_id, created_at)
SELECT 1000 + id, 1, id, NOW()
FROM permissions;
