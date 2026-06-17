package com.worldcup.dataplatform.sync.controller;

import com.worldcup.dataplatform.auth.dto.CurrentAdminUserResponse;
import com.worldcup.dataplatform.auth.security.AdminUserContext;
import com.worldcup.dataplatform.common.api.ApiResponse;
import com.worldcup.dataplatform.common.error.BusinessException;
import com.worldcup.dataplatform.common.error.ErrorCode;
import com.worldcup.dataplatform.common.pagination.PageResult;
import com.worldcup.dataplatform.common.web.TraceIdHolder;
import com.worldcup.dataplatform.sync.dto.SyncJobDeadLetterReplayRequest;
import com.worldcup.dataplatform.sync.dto.SyncJobMutationContext;
import com.worldcup.dataplatform.sync.dto.SyncJobQuery;
import com.worldcup.dataplatform.sync.dto.SyncJobResponse;
import com.worldcup.dataplatform.sync.dto.SyncJobRetryRequest;
import com.worldcup.dataplatform.sync.service.SyncJobService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AdminSyncJobController {

    private final SyncJobService syncJobService;

    public AdminSyncJobController(SyncJobService syncJobService) {
        this.syncJobService = syncJobService;
    }

    @GetMapping("/api/admin/sync-jobs")
    public ApiResponse<PageResult<SyncJobResponse>> findSyncJobs(
            @RequestParam(required = false) String jobCode,
            @RequestParam(required = false) String jobBatchId,
            @RequestParam(required = false) Long sourceId,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer pageSize
    ) {
        return ApiResponse.ok(syncJobService.findPage(new SyncJobQuery(
                jobCode,
                jobBatchId,
                sourceId,
                status,
                page,
                pageSize
        )));
    }

    @GetMapping("/api/admin/sync-jobs/{jobId}")
    public ApiResponse<SyncJobResponse> findSyncJob(@PathVariable Long jobId) {
        return ApiResponse.ok(syncJobService.findById(jobId));
    }

    @PostMapping("/api/admin/sync-jobs/{jobId}/retry")
    public ApiResponse<SyncJobResponse> retrySyncJob(
            @PathVariable Long jobId,
            @Valid @RequestBody SyncJobRetryRequest request,
            HttpServletRequest servletRequest
    ) {
        return ApiResponse.ok(syncJobService.retry(jobId, request, mutationContext(servletRequest)));
    }

    @PostMapping("/api/admin/sync-jobs/{jobId}/dead-letter/replay")
    public ApiResponse<SyncJobResponse> replayDeadLetterSyncJob(
            @PathVariable Long jobId,
            @Valid @RequestBody SyncJobDeadLetterReplayRequest request,
            HttpServletRequest servletRequest
    ) {
        return ApiResponse.ok(syncJobService.replayDeadLetter(jobId, request, mutationContext(servletRequest)));
    }

    private SyncJobMutationContext mutationContext(HttpServletRequest request) {
        CurrentAdminUserResponse currentUser = AdminUserContext.current();
        if (currentUser == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "missing access token");
        }
        return new SyncJobMutationContext(
                currentUser.username(),
                TraceIdHolder.current(),
                TraceIdHolder.current(),
                request.getRemoteAddr(),
                request.getHeader("User-Agent")
        );
    }
}
