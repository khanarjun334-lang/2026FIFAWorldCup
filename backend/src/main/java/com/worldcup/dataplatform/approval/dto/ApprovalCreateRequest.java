package com.worldcup.dataplatform.approval.dto;

import jakarta.validation.constraints.NotBlank;

public record ApprovalCreateRequest(
        @NotBlank String approvalType,
        @NotBlank String targetType,
        @NotBlank String targetId,
        String reason
) {
}
