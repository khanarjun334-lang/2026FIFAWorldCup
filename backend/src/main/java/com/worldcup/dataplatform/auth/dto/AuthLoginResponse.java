package com.worldcup.dataplatform.auth.dto;

import java.time.LocalDateTime;

public record AuthLoginResponse(
        String accessToken,
        String tokenType,
        LocalDateTime expiresAt,
        CurrentAdminUserResponse user
) {
}
