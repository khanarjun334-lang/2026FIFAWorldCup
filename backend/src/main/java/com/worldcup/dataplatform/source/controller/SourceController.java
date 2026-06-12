package com.worldcup.dataplatform.source.controller;

import com.worldcup.dataplatform.auth.dto.CurrentAdminUserResponse;
import com.worldcup.dataplatform.auth.security.AdminUserContext;
import com.worldcup.dataplatform.common.api.ApiResponse;
import com.worldcup.dataplatform.common.error.BusinessException;
import com.worldcup.dataplatform.common.error.ErrorCode;
import com.worldcup.dataplatform.common.pagination.PageResult;
import com.worldcup.dataplatform.common.web.TraceIdHolder;
import com.worldcup.dataplatform.source.dto.SourceCreateRequest;
import com.worldcup.dataplatform.source.dto.SourceEnableRequest;
import com.worldcup.dataplatform.source.dto.SourceMutationContext;
import com.worldcup.dataplatform.source.dto.SourceQuery;
import com.worldcup.dataplatform.source.dto.SourceResponse;
import com.worldcup.dataplatform.source.dto.SourceUpdateRequest;
import com.worldcup.dataplatform.source.service.SourceService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SourceController {

    private final SourceService sourceService;

    public SourceController(SourceService sourceService) {
        this.sourceService = sourceService;
    }

    @GetMapping("/api/admin/sources")
    public ApiResponse<PageResult<SourceResponse>> findSources(
            @RequestParam(required = false) String type,
            @RequestParam(required = false) Boolean enabled,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer pageSize
    ) {
        return ApiResponse.ok(sourceService.findPage(new SourceQuery(type, enabled, keyword, page, pageSize)));
    }

    @GetMapping("/api/admin/sources/{sourceId}")
    public ApiResponse<SourceResponse> findSource(@PathVariable Long sourceId) {
        return ApiResponse.ok(sourceService.findById(sourceId));
    }

    @PostMapping("/api/admin/sources")
    public ApiResponse<SourceResponse> createSource(
            @Valid @RequestBody SourceCreateRequest request,
            HttpServletRequest servletRequest
    ) {
        return ApiResponse.ok(sourceService.create(request, mutationContext(servletRequest)));
    }

    @PutMapping("/api/admin/sources/{sourceId}")
    public ApiResponse<SourceResponse> updateSource(
            @PathVariable Long sourceId,
            @Valid @RequestBody SourceUpdateRequest request,
            HttpServletRequest servletRequest
    ) {
        return ApiResponse.ok(sourceService.update(sourceId, request, mutationContext(servletRequest)));
    }

    @PatchMapping("/api/admin/sources/{sourceId}/enabled")
    public ApiResponse<SourceResponse> setEnabled(
            @PathVariable Long sourceId,
            @Valid @RequestBody SourceEnableRequest request,
            HttpServletRequest servletRequest
    ) {
        return ApiResponse.ok(sourceService.setEnabled(sourceId, request.enabled(), mutationContext(servletRequest)));
    }

    private SourceMutationContext mutationContext(HttpServletRequest request) {
        CurrentAdminUserResponse currentUser = AdminUserContext.current();
        if (currentUser == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "missing access token");
        }
        return new SourceMutationContext(
                currentUser.username(),
                TraceIdHolder.current(),
                TraceIdHolder.current(),
                request.getRemoteAddr(),
                request.getHeader("User-Agent")
        );
    }
}
