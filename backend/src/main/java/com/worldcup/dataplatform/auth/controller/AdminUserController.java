package com.worldcup.dataplatform.auth.controller;

import com.worldcup.dataplatform.auth.dto.AdminUserCreateRequest;
import com.worldcup.dataplatform.auth.dto.AdminUserEnabledRequest;
import com.worldcup.dataplatform.auth.dto.AdminUserListItemResponse;
import com.worldcup.dataplatform.auth.dto.AdminUserManagementResponse;
import com.worldcup.dataplatform.auth.dto.AdminUserMutationContext;
import com.worldcup.dataplatform.auth.dto.AdminUserRoleUpdateRequest;
import com.worldcup.dataplatform.auth.dto.CurrentAdminUserResponse;
import com.worldcup.dataplatform.auth.security.AdminUserContext;
import com.worldcup.dataplatform.auth.service.AdminUserManagementService;
import com.worldcup.dataplatform.auth.service.AdminUserQueryService;
import com.worldcup.dataplatform.common.api.ApiResponse;
import com.worldcup.dataplatform.common.error.BusinessException;
import com.worldcup.dataplatform.common.error.ErrorCode;
import com.worldcup.dataplatform.common.web.TraceIdHolder;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AdminUserController {

    private final AdminUserQueryService adminUserQueryService;
    private final AdminUserManagementService adminUserManagementService;

    public AdminUserController(
            AdminUserQueryService adminUserQueryService,
            AdminUserManagementService adminUserManagementService
    ) {
        this.adminUserQueryService = adminUserQueryService;
        this.adminUserManagementService = adminUserManagementService;
    }

    @GetMapping("/api/admin/users")
    public ApiResponse<List<AdminUserListItemResponse>> findUsers() {
        return ApiResponse.ok(adminUserQueryService.findAll());
    }

    @PostMapping("/api/admin/users")
    public ApiResponse<AdminUserManagementResponse> createUser(
            @Valid @RequestBody AdminUserCreateRequest request,
            HttpServletRequest servletRequest
    ) {
        return ApiResponse.ok(adminUserManagementService.create(request, mutationContext(servletRequest)));
    }

    @PatchMapping("/api/admin/users/{userId}/enabled")
    public ApiResponse<AdminUserManagementResponse> updateUserEnabled(
            @PathVariable Long userId,
            @Valid @RequestBody AdminUserEnabledRequest request,
            HttpServletRequest servletRequest
    ) {
        return ApiResponse.ok(adminUserManagementService.updateEnabled(userId, request, mutationContext(servletRequest)));
    }

    @PutMapping("/api/admin/users/{userId}/roles")
    public ApiResponse<AdminUserManagementResponse> updateUserRoles(
            @PathVariable Long userId,
            @Valid @RequestBody AdminUserRoleUpdateRequest request,
            HttpServletRequest servletRequest
    ) {
        return ApiResponse.ok(adminUserManagementService.updateRoles(userId, request, mutationContext(servletRequest)));
    }

    private AdminUserMutationContext mutationContext(HttpServletRequest request) {
        CurrentAdminUserResponse currentUser = AdminUserContext.current();
        if (currentUser == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "missing access token");
        }
        return new AdminUserMutationContext(
                currentUser.id(),
                currentUser.username(),
                TraceIdHolder.current(),
                TraceIdHolder.current(),
                request.getRemoteAddr(),
                request.getHeader("User-Agent")
        );
    }
}
