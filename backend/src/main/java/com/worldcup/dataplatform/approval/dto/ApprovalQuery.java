package com.worldcup.dataplatform.approval.dto;

public record ApprovalQuery(
        String approvalType,
        String targetType,
        String targetId,
        String status,
        String requestedBy,
        String approvedBy,
        Integer page,
        Integer pageSize
) {
}
