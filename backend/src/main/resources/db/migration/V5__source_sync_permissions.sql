INSERT INTO permissions (id, permission_code, permission_name, resource_type, action, created_at, updated_at) VALUES
(7, 'source:read', 'Read sources', 'source', 'read', NOW(), NOW()),
(8, 'source:write', 'Write sources', 'source', 'write', NOW(), NOW()),
(9, 'sync:read', 'Read sync jobs', 'sync', 'read', NOW(), NOW()),
(10, 'sync:write', 'Write sync jobs', 'sync', 'write', NOW(), NOW());

INSERT INTO role_permissions (id, role_id, permission_id, created_at) VALUES
(2007, 1, 7, NOW()),
(2008, 1, 8, NOW()),
(2009, 1, 9, NOW()),
(2010, 1, 10, NOW());
