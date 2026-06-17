package com.worldcup.dataplatform.publicapi.dto;

public record PublicHomeMetricResponse(
        String key,
        String label,
        long value
) {
}
