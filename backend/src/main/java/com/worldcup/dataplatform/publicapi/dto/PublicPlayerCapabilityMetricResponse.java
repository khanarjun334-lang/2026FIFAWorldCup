package com.worldcup.dataplatform.publicapi.dto;

import java.math.BigDecimal;

public record PublicPlayerCapabilityMetricResponse(
        String code,
        String label,
        BigDecimal value,
        String unit
) {
}
