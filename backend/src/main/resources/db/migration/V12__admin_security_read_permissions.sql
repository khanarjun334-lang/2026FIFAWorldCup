INSERT INTO permissions (id, permission_code, permission_name, resource_type, action, created_at, updated_at) VALUES
(22, 'user:read', 'Read admin users', 'user', 'read', NOW(), NOW()),
(23, 'role:read', 'Read roles', 'role', 'read', NOW(), NOW()),
(24, 'permission:read', 'Read permissions', 'permission', 'read', NOW(), NOW()),
(25, 'dictionary:read', 'Read admin dictionaries', 'dictionary', 'read', NOW(), NOW());

INSERT INTO role_permissions (id, role_id, permission_id, created_at) VALUES
(2022, 1, 22, NOW()),
(2023, 1, 23, NOW()),
(2024, 1, 24, NOW()),
(2025, 1, 25, NOW());
