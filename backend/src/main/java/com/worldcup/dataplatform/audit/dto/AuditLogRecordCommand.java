package com.worldcup.dataplatform.audit.dto;

public record AuditLogRecordCommand(
        String actor,
        String action,
        String targetType,
        String targetId,
        String requestId,
        String traceId,
        String ipAddress,
        String userAgent,
        String beforeData,
        String afterData,
        String result
) {
}
