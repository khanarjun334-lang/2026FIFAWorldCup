INSERT INTO permissions (id, permission_code, permission_name, resource_type, action, created_at, updated_at) VALUES
(21, 'publication:read', 'Read publications', 'publication', 'read', NOW(), NOW());

INSERT INTO role_permissions (id, role_id, permission_id, created_at) VALUES
(2021, 1, 21, NOW());
