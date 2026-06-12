package com.worldcup.dataplatform.fact.dto;

public record FactMutationContext(
        String actor,
        String requestId,
        String traceId,
        String ipAddress,
        String userAgent
) {
}
