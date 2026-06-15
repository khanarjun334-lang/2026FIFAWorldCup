INSERT INTO admin_users (id, username, display_name, password_hash, enabled, created_at, updated_at) VALUES
(1, 'admin', 'Local Admin', '$2a$10$D35Kh7Hyf4XKMQHWj3P3JuZUYTvvD.EZPz6njbtwptTOnbQlp2aDm', TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

INSERT INTO admin_user_roles (id, user_id, role_id, created_at) VALUES
(1, 1, 1, CURRENT_TIMESTAMP);

INSERT INTO role_permissions (id, role_id, permission_id, created_at)
SELECT 1000 + id, 1, id, CURRENT_TIMESTAMP
FROM permissions;
