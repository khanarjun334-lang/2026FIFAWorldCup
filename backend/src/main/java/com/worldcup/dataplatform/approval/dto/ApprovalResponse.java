package com.worldcup.dataplatform.approval.dto;

import com.worldcup.dataplatform.approval.model.Approval;
import java.time.LocalDateTime;

public record ApprovalResponse(
        Long id,
        String approvalType,
        String targetType,
        String targetId,
        String requestedBy,
        String approvedBy,
        String status,
        String reason,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        LocalDateTime resolvedAt
) {

    public static ApprovalResponse from(Approval approval) {
        return new ApprovalResponse(
                approval.getId(),
                approval.getApprovalType(),
                approval.getTargetType(),
                approval.getTargetId(),
                approval.getRequestedBy(),
                approval.getApprovedBy(),
                approval.getStatus(),
                approval.getReason(),
                approval.getCreatedAt(),
                approval.getUpdatedAt(),
                approval.getResolvedAt()
        );
    }
}
