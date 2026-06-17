package com.worldcup.dataplatform.auth.dto;

import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public record AdminUserRoleUpdateRequest(
        @NotEmpty List<Long> roleIds
) {
}
