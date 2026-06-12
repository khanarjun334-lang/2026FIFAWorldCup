package com.worldcup.dataplatform.auth.service;

import com.worldcup.dataplatform.auth.dto.PermissionResponse;
import com.worldcup.dataplatform.auth.dto.RoleResponse;
import com.worldcup.dataplatform.auth.mapper.PermissionMapper;
import com.worldcup.dataplatform.auth.mapper.RoleMapper;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class RolePermissionQueryService {

    private final RoleMapper roleMapper;
    private final PermissionMapper permissionMapper;

    public RolePermissionQueryService(RoleMapper roleMapper, PermissionMapper permissionMapper) {
        this.roleMapper = roleMapper;
        this.permissionMapper = permissionMapper;
    }

    public List<RoleResponse> findRoles() {
        return roleMapper.selectAll()
                .stream()
                .map(role -> new RoleResponse(
                        role.getId(),
                        role.getRoleCode(),
                        role.getRoleName(),
                        role.getDescription()
                ))
                .toList();
    }

    public List<PermissionResponse> findPermissions() {
        return permissionMapper.selectAll()
                .stream()
                .map(permission -> new PermissionResponse(
                        permission.getId(),
                        permission.getPermissionCode(),
                        permission.getPermissionName(),
                        permission.getResourceType(),
                        permission.getAction()
                ))
                .toList();
    }
}
