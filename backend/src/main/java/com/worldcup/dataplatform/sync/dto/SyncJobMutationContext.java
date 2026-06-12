package com.worldcup.dataplatform.sync.dto;

public record SyncJobMutationContext(
        String actor,
        String requestId,
        String traceId,
        String ipAddress,
        String userAgent
) {
}
