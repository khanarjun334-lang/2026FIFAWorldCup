package com.worldcup.dataplatform.approval.controller;

import com.worldcup.dataplatform.approval.dto.ApprovalCreateRequest;
import com.worldcup.dataplatform.approval.dto.ApprovalDecisionRequest;
import com.worldcup.dataplatform.approval.dto.ApprovalMutationContext;
import com.worldcup.dataplatform.approval.dto.ApprovalQuery;
import com.worldcup.dataplatform.approval.dto.ApprovalResponse;
import com.worldcup.dataplatform.approval.service.ApprovalService;
import com.worldcup.dataplatform.auth.dto.CurrentAdminUserResponse;
import com.worldcup.dataplatform.auth.security.AdminUserContext;
import com.worldcup.dataplatform.common.api.ApiResponse;
import com.worldcup.dataplatform.common.error.BusinessException;
import com.worldcup.dataplatform.common.error.ErrorCode;
import com.worldcup.dataplatform.common.pagination.PageResult;
import com.worldcup.dataplatform.common.web.TraceIdHolder;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ApprovalController {

    private final ApprovalService approvalService;

    public ApprovalController(ApprovalService approvalService) {
        this.approvalService = approvalService;
    }

    @GetMapping("/api/admin/approvals")
    public ApiResponse<PageResult<ApprovalResponse>> findApprovals(
            @RequestParam(required = false) String approvalType,
            @RequestParam(required = false) String targetType,
            @RequestParam(required = false) String targetId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String requestedBy,
            @RequestParam(required = false) String approvedBy,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer pageSize
    ) {
        return ApiResponse.ok(approvalService.findPage(new ApprovalQuery(
                approvalType,
                targetType,
                targetId,
                status,
                requestedBy,
                approvedBy,
                page,
                pageSize
        )));
    }

    @GetMapping("/api/admin/approvals/{approvalId}")
    public ApiResponse<ApprovalResponse> findApproval(@PathVariable Long approvalId) {
        return ApiResponse.ok(approvalService.findById(approvalId));
    }

    @PostMapping("/api/admin/approvals")
    public ApiResponse<ApprovalResponse> createApproval(
            @Valid @RequestBody ApprovalCreateRequest request,
            HttpServletRequest servletRequest
    ) {
        return ApiResponse.ok(approvalService.create(request, mutationContext(servletRequest)));
    }

    @PostMapping("/api/admin/approvals/{approvalId}/approve")
    public ApiResponse<ApprovalResponse> approve(
            @PathVariable Long approvalId,
            @RequestBody(required = false) ApprovalDecisionRequest request,
            HttpServletRequest servletRequest
    ) {
        return ApiResponse.ok(approvalService.approve(
                approvalId,
                request == null ? new ApprovalDecisionRequest(null) : request,
                mutationContext(servletRequest)
        ));
    }

    @PostMapping("/api/admin/approvals/{approvalId}/reject")
    public ApiResponse<ApprovalResponse> reject(
            @PathVariable Long approvalId,
            @RequestBody(required = false) ApprovalDecisionRequest request,
            HttpServletRequest servletRequest
    ) {
        return ApiResponse.ok(approvalService.reject(
                approvalId,
                request == null ? new ApprovalDecisionRequest(null) : request,
                mutationContext(servletRequest)
        ));
    }

    private ApprovalMutationContext mutationContext(HttpServletRequest request) {
        CurrentAdminUserResponse currentUser = AdminUserContext.current();
        if (currentUser == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "missing access token");
        }
        return new ApprovalMutationContext(
                currentUser.username(),
                TraceIdHolder.current(),
                TraceIdHolder.current(),
                request.getRemoteAddr(),
                request.getHeader("User-Agent")
        );
    }
}
