package com.worldcup.dataplatform.publicapi.dto;

public record PublicSnapshotQuery(
        String entityType,
        String keyword,
        Integer page,
        Integer pageSize
) {
}
