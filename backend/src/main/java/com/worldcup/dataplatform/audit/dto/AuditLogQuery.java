package com.worldcup.dataplatform.audit.dto;

public record AuditLogQuery(
        String actor,
        String action,
        String targetType,
        String targetId,
        Integer page,
        Integer pageSize
) {
}
