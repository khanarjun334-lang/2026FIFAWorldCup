package com.worldcup.dataplatform.auth.dto;

import java.time.LocalDateTime;
import java.util.List;

public record AdminUserManagementResponse(
        Long id,
        String username,
        String displayName,
        Boolean enabled,
        List<RoleResponse> roles,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
