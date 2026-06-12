package com.worldcup.dataplatform.auth.controller;

import com.worldcup.dataplatform.auth.dto.AdminUserListItemResponse;
import com.worldcup.dataplatform.auth.service.AdminUserQueryService;
import com.worldcup.dataplatform.common.api.ApiResponse;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AdminUserController {

    private final AdminUserQueryService adminUserQueryService;

    public AdminUserController(AdminUserQueryService adminUserQueryService) {
        this.adminUserQueryService = adminUserQueryService;
    }

    @GetMapping("/api/admin/users")
    public ApiResponse<List<AdminUserListItemResponse>> findUsers() {
        return ApiResponse.ok(adminUserQueryService.findAll());
    }
}
