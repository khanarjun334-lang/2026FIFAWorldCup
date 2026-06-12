package com.worldcup.dataplatform.evidence.dto;

import com.worldcup.dataplatform.evidence.model.Evidence;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record EvidenceResponse(
        Long id,
        Long factId,
        Long sourceId,
        String url,
        String sourceTitle,
        String excerpt,
        String snapshotUrl,
        LocalDateTime capturedAt,
        BigDecimal reliabilityScore,
        Boolean conflict,
        Object rawPayload,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {

    public static EvidenceResponse from(Evidence evidence, Object rawPayload) {
        return new EvidenceResponse(
                evidence.getId(),
                evidence.getFactId(),
                evidence.getSourceId(),
                evidence.getUrl(),
                evidence.getSourceTitle(),
                evidence.getExcerpt(),
                evidence.getSnapshotUrl(),
                evidence.getCapturedAt(),
                evidence.getReliabilityScore(),
                evidence.getConflict(),
                rawPayload,
                evidence.getCreatedAt(),
                evidence.getUpdatedAt()
        );
    }
}
