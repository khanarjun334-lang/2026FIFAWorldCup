package com.worldcup.dataplatform.adminoverview.controller;

import com.worldcup.dataplatform.adminoverview.dto.AdminDashboardResponse;
import com.worldcup.dataplatform.adminoverview.service.AdminDashboardService;
import com.worldcup.dataplatform.auth.security.AdminUserContext;
import com.worldcup.dataplatform.common.api.ApiResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AdminDashboardController {

    private final AdminDashboardService adminDashboardService;

    public AdminDashboardController(AdminDashboardService adminDashboardService) {
        this.adminDashboardService = adminDashboardService;
    }

    @GetMapping("/api/admin/dashboard")
    public ApiResponse<AdminDashboardResponse> overview() {
        return ApiResponse.ok(adminDashboardService.overview(AdminUserContext.current()));
    }
}
