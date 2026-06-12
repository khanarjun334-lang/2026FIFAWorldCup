INSERT INTO permissions (id, permission_code, permission_name, resource_type, action, created_at, updated_at) VALUES
(11, 'approval:read', 'Read approvals', 'approval', 'read', NOW(), NOW()),
(12, 'approval:write', 'Write approvals', 'approval', 'write', NOW(), NOW());

INSERT INTO role_permissions (id, role_id, permission_id, created_at) VALUES
(2011, 1, 11, NOW()),
(2012, 1, 12, NOW());
