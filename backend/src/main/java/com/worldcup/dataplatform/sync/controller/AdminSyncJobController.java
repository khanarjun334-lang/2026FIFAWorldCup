package com.worldcup.dataplatform.sync.controller;

import com.worldcup.dataplatform.common.api.ApiResponse;
import com.worldcup.dataplatform.common.pagination.PageResult;
import com.worldcup.dataplatform.sync.dto.SyncJobQuery;
import com.worldcup.dataplatform.sync.dto.SyncJobResponse;
import com.worldcup.dataplatform.sync.service.SyncJobService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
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
}
