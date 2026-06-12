package com.worldcup.dataplatform.sync.dto;

import jakarta.validation.constraints.NotBlank;

public record SyncJobRetryRequest(
        @NotBlank String jobBatchId,
        String reason
) {
}
