package com.worldcup.dataplatform.adminoperations.controller;

import com.worldcup.dataplatform.adminoperations.dto.AdminDataOperationsOverviewResponse;
import com.worldcup.dataplatform.adminoperations.service.AdminDataOperationsService;
import com.worldcup.dataplatform.auth.security.AdminUserContext;
import com.worldcup.dataplatform.common.api.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AdminDataOperationsController {

    private final AdminDataOperationsService adminDataOperationsService;

    public AdminDataOperationsController(AdminDataOperationsService adminDataOperationsService) {
        this.adminDataOperationsService = adminDataOperationsService;
    }

    @GetMapping("/api/admin/data-operations/overview")
    public ApiResponse<AdminDataOperationsOverviewResponse> overview() {
        return ApiResponse.ok(adminDataOperationsService.overview(AdminUserContext.current()));
    }
}
