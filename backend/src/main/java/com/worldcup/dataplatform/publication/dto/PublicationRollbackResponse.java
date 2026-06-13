package com.worldcup.dataplatform.publication.dto;

public record PublicationRollbackResponse(
        String publicationBatchId,
        int affectedSnapshotCount,
        String reason
) {
}
