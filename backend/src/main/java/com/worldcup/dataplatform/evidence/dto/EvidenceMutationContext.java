package com.worldcup.dataplatform.evidence.dto;

public record EvidenceMutationContext(
        String actor,
        String requestId,
        String traceId,
        String ipAddress,
        String userAgent
) {
}
