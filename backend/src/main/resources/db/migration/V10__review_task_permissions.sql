INSERT INTO permissions (id, permission_code, permission_name, resource_type, action, created_at, updated_at) VALUES
(19, 'review:read', 'Read review tasks', 'review', 'read', NOW(), NOW()),
(20, 'review:write', 'Write review tasks', 'review', 'write', NOW(), NOW());

INSERT INTO role_permissions (id, role_id, permission_id, created_at) VALUES
(2019, 1, 19, NOW()),
(2020, 1, 20, NOW());
