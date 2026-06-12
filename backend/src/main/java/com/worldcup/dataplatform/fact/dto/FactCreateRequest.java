package com.worldcup.dataplatform.fact.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record FactCreateRequest(
        @NotBlank String entityType,
        @NotBlank String entityId,
        @NotBlank String factKey,
        @NotBlank String valueType,
        @NotNull Object valueJson,
        LocalDateTime effectiveAt,
        String sourceHash,
        BigDecimal confidence,
        String summary
) {
}
