package com.worldcup.dataplatform.sync.controller;

import com.worldcup.dataplatform.common.api.ApiResponse;
import com.worldcup.dataplatform.common.web.TraceIdHolder;
import com.worldcup.dataplatform.sync.dto.SyncJobDeadLetterReplayRequest;
import com.worldcup.dataplatform.sync.dto.SyncJobMutationContext;
import com.worldcup.dataplatform.sync.dto.SyncJobReportRequest;
import com.worldcup.dataplatform.sync.dto.SyncJobResponse;
import com.worldcup.dataplatform.sync.dto.SyncJobRetryRequest;
import com.worldcup.dataplatform.sync.dto.SyncJobRunRequest;
import com.worldcup.dataplatform.sync.service.SyncJobService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class InternalSyncJobController {

    private static final String ACTOR_HEADER = "X-Actor";

    private final SyncJobService syncJobService;

    public InternalSyncJobController(SyncJobService syncJobService) {
        this.syncJobService = syncJobService;
    }

    @PostMapping("/api/internal/sync-jobs/{jobCode}/run")
    public ApiResponse<SyncJobResponse> run(
            @PathVariable String jobCode,
            @Valid @RequestBody SyncJobRunRequest request,
            HttpServletRequest servletRequest
    ) {
        return ApiResponse.ok(syncJobService.run(jobCode, request, mutationContext(servletRequest)));
    }

    @PostMapping("/api/internal/sync-jobs/{jobId}/report")
    public ApiResponse<SyncJobResponse> report(
            @PathVariable Long jobId,
            @Valid @RequestBody SyncJobReportRequest request,
            HttpServletRequest servletRequest
    ) {
        return ApiResponse.ok(syncJobService.report(jobId, request, mutationContext(servletRequest)));
    }

    @PostMapping("/api/internal/sync-jobs/{jobId}/retry")
    public ApiResponse<SyncJobResponse> retry(
            @PathVariable Long jobId,
            @Valid @RequestBody SyncJobRetryRequest request,
            HttpServletRequest servletRequest
    ) {
        return ApiResponse.ok(syncJobService.retry(jobId, request, mutationContext(servletRequest)));
    }

    @PostMapping("/api/internal/sync-jobs/{jobId}/dead-letter/replay")
    public ApiResponse<SyncJobResponse> replayDeadLetter(
            @PathVariable Long jobId,
            @Valid @RequestBody SyncJobDeadLetterReplayRequest request,
            HttpServletRequest servletRequest
    ) {
        return ApiResponse.ok(syncJobService.replayDeadLetter(jobId, request, mutationContext(servletRequest)));
    }

    private SyncJobMutationContext mutationContext(HttpServletRequest request) {
        String actor = request.getHeader(ACTOR_HEADER);
        return new SyncJobMutationContext(
                StringUtils.hasText(actor) ? actor.trim() : "internal",
                TraceIdHolder.current(),
                TraceIdHolder.current(),
                request.getRemoteAddr(),
                request.getHeader("User-Agent")
        );
    }
}
