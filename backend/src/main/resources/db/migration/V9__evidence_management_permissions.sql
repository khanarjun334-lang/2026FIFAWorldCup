INSERT INTO permissions (id, permission_code, permission_name, resource_type, action, created_at, updated_at) VALUES
(17, 'evidence:read', 'Read evidences', 'evidence', 'read', NOW(), NOW()),
(18, 'evidence:write', 'Write evidences', 'evidence', 'write', NOW(), NOW());

INSERT INTO role_permissions (id, role_id, permission_id, created_at) VALUES
(2017, 1, 17, NOW()),
(2018, 1, 18, NOW());
