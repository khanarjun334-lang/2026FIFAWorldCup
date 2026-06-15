package com.worldcup.dataplatform.publicapi.dto;

import com.worldcup.dataplatform.publication.model.PublicationSnapshot;
import java.time.LocalDateTime;

public record PublicSnapshotResponse(
        Long id,
        String publicationBatchId,
        String entityType,
        String entityId,
        String factKey,
        Object snapshotJson,
        String snapshotHash,
        Integer sourceVersion,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {

    public static PublicSnapshotResponse from(PublicationSnapshot snapshot, Object snapshotJson) {
        return new PublicSnapshotResponse(
                snapshot.getId(),
                snapshot.getPublicationBatchId(),
                snapshot.getEntityType(),
                snapshot.getEntityId(),
                snapshot.getFactKey(),
                snapshotJson,
                snapshot.getSnapshotHash(),
                snapshot.getSourceVersion(),
                snapshot.getCreatedAt(),
                snapshot.getUpdatedAt()
        );
    }
}
