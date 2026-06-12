package com.worldcup.dataplatform.auth.dto;

public record AdminUserListItemResponse(
        Long id,
        String username,
        String displayName,
        Boolean enabled
) {
}
