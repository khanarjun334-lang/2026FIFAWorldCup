INSERT INTO permissions (id, permission_code, permission_name, resource_type, action, created_at, updated_at) VALUES
(15, 'fact:read', 'Read facts', 'fact', 'read', NOW(), NOW()),
(16, 'fact:write', 'Write facts', 'fact', 'write', NOW(), NOW());

INSERT INTO role_permissions (id, role_id, permission_id, created_at) VALUES
(2015, 1, 15, NOW()),
(2016, 1, 16, NOW());
