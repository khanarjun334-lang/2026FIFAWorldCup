package com.worldcup.dataplatform.review.controller;

import com.worldcup.dataplatform.auth.dto.CurrentAdminUserResponse;
import com.worldcup.dataplatform.auth.security.AdminUserContext;
import com.worldcup.dataplatform.common.api.ApiResponse;
import com.worldcup.dataplatform.common.error.BusinessException;
import com.worldcup.dataplatform.common.error.ErrorCode;
import com.worldcup.dataplatform.common.pagination.PageResult;
import com.worldcup.dataplatform.common.web.TraceIdHolder;
import com.worldcup.dataplatform.review.dto.ReviewTaskCreateRequest;
import com.worldcup.dataplatform.review.dto.ReviewTaskDecisionRequest;
import com.worldcup.dataplatform.review.dto.ReviewTaskMutationContext;
import com.worldcup.dataplatform.review.dto.ReviewTaskQuery;
import com.worldcup.dataplatform.review.dto.ReviewTaskResponse;
import com.worldcup.dataplatform.review.service.ReviewTaskService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ReviewTaskController {

    private final ReviewTaskService reviewTaskService;

    public ReviewTaskController(ReviewTaskService reviewTaskService) {
        this.reviewTaskService = reviewTaskService;
    }

    @GetMapping("/api/admin/review-tasks")
    public ApiResponse<PageResult<ReviewTaskResponse>> findReviewTasks(
            @RequestParam(required = false) Long factId,
            @RequestParam(required = false) String assignedTo,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String decision,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer pageSize
    ) {
        return ApiResponse.ok(reviewTaskService.findPage(new ReviewTaskQuery(
                factId,
                assignedTo,
                status,
                decision,
                page,
                pageSize
        )));
    }

    @GetMapping("/api/admin/review-tasks/{taskId}")
    public ApiResponse<ReviewTaskResponse> findReviewTask(@PathVariable Long taskId) {
        return ApiResponse.ok(reviewTaskService.findById(taskId));
    }

    @PostMapping("/api/admin/review-tasks")
    public ApiResponse<ReviewTaskResponse> createReviewTask(
            @Valid @RequestBody ReviewTaskCreateRequest request,
            HttpServletRequest servletRequest
    ) {
        return ApiResponse.ok(reviewTaskService.create(request, mutationContext(servletRequest)));
    }

    @PostMapping("/api/admin/review-tasks/{taskId}/approve")
    public ApiResponse<ReviewTaskResponse> approve(
            @PathVariable Long taskId,
            @RequestBody(required = false) ReviewTaskDecisionRequest request,
            HttpServletRequest servletRequest
    ) {
        return ApiResponse.ok(reviewTaskService.approve(
                taskId,
                request == null ? new ReviewTaskDecisionRequest(null) : request,
                mutationContext(servletRequest)
        ));
    }

    @PostMapping("/api/admin/review-tasks/{taskId}/reject")
    public ApiResponse<ReviewTaskResponse> reject(
            @PathVariable Long taskId,
            @RequestBody(required = false) ReviewTaskDecisionRequest request,
            HttpServletRequest servletRequest
    ) {
        return ApiResponse.ok(reviewTaskService.reject(
                taskId,
                request == null ? new ReviewTaskDecisionRequest(null) : request,
                mutationContext(servletRequest)
        ));
    }

    @PostMapping("/api/admin/review-tasks/{taskId}/request-evidence")
    public ApiResponse<ReviewTaskResponse> requestEvidence(
            @PathVariable Long taskId,
            @RequestBody(required = false) ReviewTaskDecisionRequest request,
            HttpServletRequest servletRequest
    ) {
        return ApiResponse.ok(reviewTaskService.requestEvidence(
                taskId,
                request == null ? new ReviewTaskDecisionRequest(null) : request,
                mutationContext(servletRequest)
        ));
    }

    private ReviewTaskMutationContext mutationContext(HttpServletRequest request) {
        CurrentAdminUserResponse currentUser = AdminUserContext.current();
        if (currentUser == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "missing access token");
        }
        return new ReviewTaskMutationContext(
                currentUser.username(),
                TraceIdHolder.current(),
                TraceIdHolder.current(),
                request.getRemoteAddr(),
                request.getHeader("User-Agent")
        );
    }
}
