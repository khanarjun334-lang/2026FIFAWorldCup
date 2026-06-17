package com.worldcup.dataplatform.settings.controller;

import com.worldcup.dataplatform.common.api.ApiResponse;
import com.worldcup.dataplatform.settings.dto.AdminSettingsOverviewResponse;
import com.worldcup.dataplatform.settings.service.AdminSettingsService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AdminSettingsController {

    private final AdminSettingsService adminSettingsService;

    public AdminSettingsController(AdminSettingsService adminSettingsService) {
        this.adminSettingsService = adminSettingsService;
    }

    @GetMapping("/api/admin/settings/overview")
    public ApiResponse<AdminSettingsOverviewResponse> overview() {
        return ApiResponse.ok(adminSettingsService.overview());
    }
}
