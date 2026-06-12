package com.worldcup.dataplatform.fact.dto;

import com.worldcup.dataplatform.fact.model.Fact;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record FactResponse(
        Long id,
        String entityType,
        String entityId,
        String factKey,
        String valueType,
        Object valueJson,
        LocalDateTime effectiveAt,
        String sourceHash,
        Long versionParentId,
        BigDecimal confidence,
        String reviewState,
        String publishState,
        Integer currentVersion,
        String summary,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {

    public static FactResponse from(Fact fact, Object valueJson) {
        return new FactResponse(
                fact.getId(),
                fact.getEntityType(),
                fact.getEntityId(),
                fact.getFactKey(),
                fact.getValueType(),
                valueJson,
                fact.getEffectiveAt(),
                fact.getSourceHash(),
                fact.getVersionParentId(),
                fact.getConfidence(),
                fact.getReviewState(),
                fact.getPublishState(),
                fact.getCurrentVersion(),
                fact.getSummary(),
                fact.getCreatedAt(),
                fact.getUpdatedAt()
        );
    }
}
