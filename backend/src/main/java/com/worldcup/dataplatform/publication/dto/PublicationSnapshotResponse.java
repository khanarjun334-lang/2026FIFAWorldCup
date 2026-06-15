package com.worldcup.dataplatform.publication.dto;

import com.worldcup.dataplatform.publication.model.PublicationSnapshot;
import java.time.LocalDateTime;

public record PublicationSnapshotResponse(
        Long id,
        String publicationBatchId,
        String entityType,
        String entityId,
        String factKey,
        Object snapshotJson,
        String snapshotHash,
        Long sourceFactId,
        Integer sourceVersion,
        Boolean isCurrent,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {

    public static PublicationSnapshotResponse from(PublicationSnapshot snapshot, Object snapshotJson) {
        return new PublicationSnapshotResponse(
                snapshot.getId(),
                snapshot.getPublicationBatchId(),
                snapshot.getEntityType(),
                snapshot.getEntityId(),
                snapshot.getFactKey(),
                snapshotJson,
                snapshot.getSnapshotHash(),
                snapshot.getSourceFactId(),
                snapshot.getSourceVersion(),
                snapshot.getCurrent(),
                snapshot.getCreatedAt(),
                snapshot.getUpdatedAt()
        );
    }
}
