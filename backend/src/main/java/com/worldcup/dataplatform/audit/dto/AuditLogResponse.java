package com.worldcup.dataplatform.audit.dto;

import com.worldcup.dataplatform.audit.model.AuditLog;
import java.time.LocalDateTime;

public record AuditLogResponse(
        Long id,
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
        String result,
        LocalDateTime createdAt
) {

    public static AuditLogResponse from(AuditLog auditLog) {
        return new AuditLogResponse(
                auditLog.getId(),
                auditLog.getActor(),
                auditLog.getAction(),
                auditLog.getTargetType(),
                auditLog.getTargetId(),
                auditLog.getRequestId(),
                auditLog.getTraceId(),
                auditLog.getIpAddress(),
                auditLog.getUserAgent(),
                auditLog.getBeforeData(),
                auditLog.getAfterData(),
                auditLog.getResult(),
                auditLog.getCreatedAt()
        );
    }
}
