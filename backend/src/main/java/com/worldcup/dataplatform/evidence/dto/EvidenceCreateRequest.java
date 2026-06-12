package com.worldcup.dataplatform.evidence.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record EvidenceCreateRequest(
        @NotNull Long sourceId,
        @NotBlank String url,
        String sourceTitle,
        String excerpt,
        String snapshotUrl,
        LocalDateTime capturedAt,
        BigDecimal reliabilityScore,
        Boolean conflict,
        Object rawPayload
) {
}
