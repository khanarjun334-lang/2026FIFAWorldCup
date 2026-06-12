package com.worldcup.dataplatform.sync.dto;

import com.worldcup.dataplatform.sync.model.SyncJob;
import java.time.LocalDateTime;

public record SyncJobResponse(
        Long id,
        String jobCode,
        String jobBatchId,
        String idempotencyKey,
        Long sourceId,
        String sourceHash,
        String status,
        Integer retryCount,
        Integer maxRetryCount,
        String failureType,
        Boolean retryable,
        String deadLetterReason,
        String replayFromBatchId,
        String rawPayload,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {

    public static SyncJobResponse from(SyncJob syncJob) {
        return new SyncJobResponse(
                syncJob.getId(),
                syncJob.getJobCode(),
                syncJob.getJobBatchId(),
                syncJob.getIdempotencyKey(),
                syncJob.getSourceId(),
                syncJob.getSourceHash(),
                syncJob.getStatus(),
                syncJob.getRetryCount(),
                syncJob.getMaxRetryCount(),
                syncJob.getFailureType(),
                syncJob.getRetryable(),
                syncJob.getDeadLetterReason(),
                syncJob.getReplayFromBatchId(),
                syncJob.getRawPayload(),
                syncJob.getCreatedAt(),
                syncJob.getUpdatedAt()
        );
    }
}
