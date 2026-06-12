package com.worldcup.dataplatform.rule.dto;

public record RuleMutationContext(
        String actor,
        String requestId,
        String traceId,
        String ipAddress,
        String userAgent
) {
}
