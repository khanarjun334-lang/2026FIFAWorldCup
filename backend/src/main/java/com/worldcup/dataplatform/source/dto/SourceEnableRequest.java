package com.worldcup.dataplatform.source.dto;

import jakarta.validation.constraints.NotNull;

public record SourceEnableRequest(
        @NotNull Boolean enabled
) {
}
