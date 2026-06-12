package com.worldcup.dataplatform.auth.dto;

import java.util.List;

public record CurrentAdminUserResponse(
        Long id,
        String username,
        String displayName,
        List<String> roles,
        List<String> permissions
) {
}
