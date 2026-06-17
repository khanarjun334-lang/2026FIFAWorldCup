package com.worldcup.dataplatform.projection.controller;

import com.worldcup.dataplatform.common.api.ApiResponse;
import com.worldcup.dataplatform.projection.dto.ProjectionIntegrityResponse;
import com.worldcup.dataplatform.projection.service.ProjectionIntegrityService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ProjectionIntegrityController {

    private final ProjectionIntegrityService projectionIntegrityService;

    public ProjectionIntegrityController(ProjectionIntegrityService projectionIntegrityService) {
        this.projectionIntegrityService = projectionIntegrityService;
    }

    @GetMapping("/api/admin/projection-integrity/public")
    public ApiResponse<ProjectionIntegrityResponse> checkPublicProjectionIntegrity() {
        return ApiResponse.ok(projectionIntegrityService.checkPublicProjections());
    }
}
