package com.worldcup.dataplatform.adminentity.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record AdminEntityFactResponse(
        Long id,
        String factKey,
        String valueType,
        Object valueJson,
        BigDecimal confidence,
        String reviewState,
        String publishState,
        Integer currentVersion,
        String summary,
        LocalDateTime updatedAt
) {
}
