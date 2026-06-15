package com.worldcup.dataplatform.publicapi.dto;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public record PublicEntitySnapshotResponse(
        String entityType,
        String entityId,
        Map<String, Object> facts,
        List<PublicSnapshotResponse> snapshots,
        LocalDateTime updatedAt
) {
}
