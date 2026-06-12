package com.worldcup.dataplatform.source.dto;

public record SourceMutationContext(
        String actor,
        String requestId,
        String traceId,
        String ipAddress,
        String userAgent
) {
}
