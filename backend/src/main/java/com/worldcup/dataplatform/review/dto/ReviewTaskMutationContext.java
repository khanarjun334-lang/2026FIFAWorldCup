package com.worldcup.dataplatform.review.dto;

public record ReviewTaskMutationContext(
        String actor,
        String requestId,
        String traceId,
        String ipAddress,
        String userAgent
) {
}
