package com.worldcup.dataplatform.sync.dto;

import jakarta.validation.constraints.NotBlank;

public record SyncJobRunRequest(
        @NotBlank String jobBatchId,
        @NotBlank String idempotencyKey,
        Long sourceId,
        String sourceHash,
        String replayFromBatchId,
        Object rawPayload
) {
}
