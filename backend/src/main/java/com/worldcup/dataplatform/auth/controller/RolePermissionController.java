package com.worldcup.dataplatform.auth.controller;

import com.worldcup.dataplatform.auth.dto.PermissionResponse;
import com.worldcup.dataplatform.auth.dto.RoleResponse;
import com.worldcup.dataplatform.auth.service.RolePermissionQueryService;
import com.worldcup.dataplatform.common.api.ApiResponse;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class RolePermissionController {

    private final RolePermissionQueryService rolePermissionQueryService;

    public RolePermissionController(RolePermissionQueryService rolePermissionQueryService) {
        this.rolePermissionQueryService = rolePermissionQueryService;
    }

    @GetMapping("/api/admin/roles")
    public ApiResponse<List<RoleResponse>> findRoles() {
        return ApiResponse.ok(rolePermissionQueryService.findRoles());
    }

    @GetMapping("/api/admin/permissions")
    public ApiResponse<List<PermissionResponse>> findPermissions() {
        return ApiResponse.ok(rolePermissionQueryService.findPermissions());
    }
}
