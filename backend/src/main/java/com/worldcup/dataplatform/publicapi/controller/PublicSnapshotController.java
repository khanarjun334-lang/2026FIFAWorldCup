package com.worldcup.dataplatform.publicapi.controller;

import com.worldcup.dataplatform.common.api.ApiResponse;
import com.worldcup.dataplatform.common.pagination.PageResult;
import com.worldcup.dataplatform.publicapi.dto.PublicEntitySnapshotResponse;
import com.worldcup.dataplatform.publicapi.dto.PublicSnapshotQuery;
import com.worldcup.dataplatform.publicapi.dto.PublicSnapshotResponse;
import com.worldcup.dataplatform.publicapi.service.PublicSnapshotService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PublicSnapshotController {

    private final PublicSnapshotService publicSnapshotService;

    public PublicSnapshotController(PublicSnapshotService publicSnapshotService) {
        this.publicSnapshotService = publicSnapshotService;
    }

    @GetMapping("/api/public/snapshots")
    public ApiResponse<PageResult<PublicSnapshotResponse>> findCurrentSnapshots(
            @RequestParam(required = false) String entityType,
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer pageSize
    ) {
        return ApiResponse.ok(publicSnapshotService.findCurrentPage(new PublicSnapshotQuery(
                entityType,
                keyword,
                page,
                pageSize
        )));
    }

    @GetMapping("/api/public/snapshots/{entityType}/{entityId}/facts")
    public ApiResponse<List<PublicSnapshotResponse>> findCurrentSnapshotFacts(
            @PathVariable String entityType,
            @PathVariable String entityId
    ) {
        return ApiResponse.ok(publicSnapshotService.findCurrentByEntity(entityType, entityId));
    }

    @GetMapping("/api/public/snapshots/{entityType}/{entityId}")
    public ApiResponse<PublicEntitySnapshotResponse> findCurrentSnapshot(
            @PathVariable String entityType,
            @PathVariable String entityId
    ) {
        return ApiResponse.ok(publicSnapshotService.findCurrent(entityType, entityId));
    }
}
