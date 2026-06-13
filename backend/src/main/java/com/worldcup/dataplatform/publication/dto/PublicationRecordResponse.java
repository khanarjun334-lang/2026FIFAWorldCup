package com.worldcup.dataplatform.publication.dto;

import com.worldcup.dataplatform.publication.model.PublicationRecord;
import java.time.LocalDateTime;

public record PublicationRecordResponse(
        Long id,
        Long factId,
        Integer publishedVersion,
        String publishStatus,
        String publicationBatchId,
        Long snapshotId,
        LocalDateTime publishedAt,
        String publishedBy,
        String publishNote,
        Long approvalRecordId,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {

    public static PublicationRecordResponse from(PublicationRecord record) {
        return new PublicationRecordResponse(
                record.getId(),
                record.getFactId(),
                record.getPublishedVersion(),
                record.getPublishStatus(),
                record.getPublicationBatchId(),
                record.getSnapshotId(),
                record.getPublishedAt(),
                record.getPublishedBy(),
                record.getPublishNote(),
                record.getApprovalRecordId(),
                record.getCreatedAt(),
                record.getUpdatedAt()
        );
    }
}
