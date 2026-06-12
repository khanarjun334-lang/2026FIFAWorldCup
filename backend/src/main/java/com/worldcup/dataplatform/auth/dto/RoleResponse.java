package com.worldcup.dataplatform.auth.dto;

public record RoleResponse(
        Long id,
        String roleCode,
        String roleName,
        String description
) {
}
