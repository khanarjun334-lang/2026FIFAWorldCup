package com.worldcup.dataplatform.sync.dto;

import jakarta.validation.constraints.NotBlank;

public record SyncJobReportRequest(
        @NotBlank String status,
        String failureType,
        String errorMessage,
        Integer retryCount,
        Boolean retryable
) {
}
