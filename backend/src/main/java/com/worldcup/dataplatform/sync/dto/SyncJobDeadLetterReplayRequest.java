package com.worldcup.dataplatform.sync.dto;

import jakarta.validation.constraints.NotBlank;

public record SyncJobDeadLetterReplayRequest(
        @NotBlank String replayFromBatchId,
        @NotBlank String jobBatchId,
        String reason
) {
}
