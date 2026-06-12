package com.worldcup.dataplatform.fact.controller;

import com.worldcup.dataplatform.auth.dto.CurrentAdminUserResponse;
import com.worldcup.dataplatform.auth.security.AdminUserContext;
import com.worldcup.dataplatform.common.api.ApiResponse;
import com.worldcup.dataplatform.common.error.BusinessException;
import com.worldcup.dataplatform.common.error.ErrorCode;
import com.worldcup.dataplatform.common.pagination.PageResult;
import com.worldcup.dataplatform.common.web.TraceIdHolder;
import com.worldcup.dataplatform.fact.dto.FactCreateRequest;
import com.worldcup.dataplatform.fact.dto.FactMutationContext;
import com.worldcup.dataplatform.fact.dto.FactQuery;
import com.worldcup.dataplatform.fact.dto.FactResponse;
import com.worldcup.dataplatform.fact.dto.FactStateUpdateRequest;
import com.worldcup.dataplatform.fact.service.FactService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class FactController {

    private final FactService factService;

    public FactController(FactService factService) {
        this.factService = factService;
    }

    @GetMapping("/api/admin/facts")
    public ApiResponse<PageResult<FactResponse>> findFacts(
            @RequestParam(required = false) String entityType,
            @RequestParam(required = false) String entityId,
            @RequestParam(required = false) String factKey,
            @RequestParam(required = false) String reviewState,
            @RequestParam(required = false) String publishState,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer pageSize
    ) {
        return ApiResponse.ok(factService.findPage(new FactQuery(
                entityType,
                entityId,
                factKey,
                reviewState,
                publishState,
                keyword,
                page,
                pageSize
        )));
    }

    @GetMapping("/api/admin/facts/{factId}")
    public ApiResponse<FactResponse> findFact(@PathVariable Long factId) {
        return ApiResponse.ok(factService.findById(factId));
    }

    @PostMapping("/api/admin/facts")
    public ApiResponse<FactResponse> createFact(
            @Valid @RequestBody FactCreateRequest request,
            HttpServletRequest servletRequest
    ) {
        return ApiResponse.ok(factService.create(request, mutationContext(servletRequest)));
    }

    @PutMapping("/api/admin/facts/{factId}/state")
    public ApiResponse<FactResponse> updateState(
            @PathVariable Long factId,
            @RequestBody FactStateUpdateRequest request,
            HttpServletRequest servletRequest
    ) {
        return ApiResponse.ok(factService.updateState(factId, request, mutationContext(servletRequest)));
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
