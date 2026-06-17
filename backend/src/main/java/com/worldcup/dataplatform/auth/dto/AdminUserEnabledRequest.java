package com.worldcup.dataplatform.auth.dto;

import jakarta.validation.constraints.NotNull;

public record AdminUserEnabledRequest(
        @NotNull Boolean enabled
) {
}
