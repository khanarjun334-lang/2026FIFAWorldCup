package com.worldcup.dataplatform.adminentity.controller;

import com.worldcup.dataplatform.adminentity.dto.AdminEntityQuery;
import com.worldcup.dataplatform.adminentity.dto.AdminEntityResponse;
import com.worldcup.dataplatform.adminentity.dto.AdminEntityUpsertRequest;
import com.worldcup.dataplatform.adminentity.service.AdminEntityService;
import com.worldcup.dataplatform.auth.dto.CurrentAdminUserResponse;
import com.worldcup.dataplatform.auth.security.AdminUserContext;
import com.worldcup.dataplatform.common.api.ApiResponse;
import com.worldcup.dataplatform.common.error.BusinessException;
import com.worldcup.dataplatform.common.error.ErrorCode;
import com.worldcup.dataplatform.common.pagination.PageResult;
import com.worldcup.dataplatform.common.web.TraceIdHolder;
import com.worldcup.dataplatform.fact.dto.FactMutationContext;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AdminEntityController {

    private final AdminEntityService adminEntityService;

    public AdminEntityController(AdminEntityService adminEntityService) {
        this.adminEntityService = adminEntityService;
    }

    @GetMapping("/api/admin/entities/{entityType}")
    public ApiResponse<PageResult<AdminEntityResponse>> findEntities(
            @PathVariable String entityType,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer pageSize
    ) {
        return ApiResponse.ok(adminEntityService.findPage(new AdminEntityQuery(
                entityType,
                keyword,
                page,
                pageSize
        )));
    }

    @GetMapping("/api/admin/entities/{entityType}/{entityId}")
    public ApiResponse<AdminEntityResponse> findEntity(
            @PathVariable String entityType,
            @PathVariable String entityId
    ) {
        return ApiResponse.ok(adminEntityService.findById(entityType, entityId));
    }

    @PostMapping("/api/admin/entities/{entityType}")
    public ApiResponse<AdminEntityResponse> createEntity(
            @PathVariable String entityType,
            @RequestBody AdminEntityUpsertRequest request,
            HttpServletRequest servletRequest
    ) {
        return ApiResponse.ok(adminEntityService.create(entityType, request, mutationContext(servletRequest)));
    }

    @PutMapping("/api/admin/entities/{entityType}/{entityId}")
    public ApiResponse<AdminEntityResponse> updateEntity(
            @PathVariable String entityType,
            @PathVariable String entityId,
            @RequestBody AdminEntityUpsertRequest request,
            HttpServletRequest servletRequest
    ) {
        return ApiResponse.ok(adminEntityService.update(entityType, entityId, request, mutationContext(servletRequest)));
    }

    private FactMutationContext mutationContext(HttpServletRequest request) {
        CurrentAdminUserResponse currentUser = AdminUserContext.current();
        if (currentUser == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "missing access token");
        }
        return new FactMutationContext(
                currentUser.username(),
                TraceIdHolder.current(),
                TraceIdHolder.current(),
                request.getRemoteAddr(),
                request.getHeader("User-Agent")
        );
    }
}
