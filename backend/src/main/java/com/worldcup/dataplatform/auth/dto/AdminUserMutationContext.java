package com.worldcup.dataplatform.auth.dto;

public record AdminUserMutationContext(
        Long actorUserId,
        String actor,
        String requestId,
        String traceId,
        String ipAddress,
        String userAgent
) {
}
