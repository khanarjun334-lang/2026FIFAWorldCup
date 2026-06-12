package com.worldcup.dataplatform.auth.dto;

public record PermissionResponse(
        Long id,
        String permissionCode,
        String permissionName,
        String resourceType,
        String action
) {
}
