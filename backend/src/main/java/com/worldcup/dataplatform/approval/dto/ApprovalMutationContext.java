package com.worldcup.dataplatform.approval.dto;

public record ApprovalMutationContext(
        String actor,
        String requestId,
        String traceId,
        String ipAddress,
        String userAgent
) {
}
