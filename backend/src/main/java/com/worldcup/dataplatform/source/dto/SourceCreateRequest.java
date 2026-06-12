package com.worldcup.dataplatform.source.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record SourceCreateRequest(
        @NotBlank String name,
        @NotBlank String type,
        @NotBlank String baseUrl,
        @NotNull @Min(1) @Max(5) Integer authorityLevel,
        Boolean enabled,
        String notes
) {
}
