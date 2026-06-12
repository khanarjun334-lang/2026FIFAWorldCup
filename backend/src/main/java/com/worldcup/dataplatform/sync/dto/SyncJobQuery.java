package com.worldcup.dataplatform.sync.dto;

public record SyncJobQuery(
        String jobCode,
        String jobBatchId,
        Long sourceId,
        String status,
        Integer page,
        Integer pageSize
) {
}
