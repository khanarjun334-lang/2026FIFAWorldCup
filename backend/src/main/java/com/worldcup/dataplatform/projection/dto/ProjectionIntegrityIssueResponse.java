package com.worldcup.dataplatform.projection.dto;

public record ProjectionIntegrityIssueResponse(
        String severity,
        String entityType,
        String entityId,
        String field,
        String message,
        String publicationBatchId,
        String referencedEntityType,
        String referencedEntityId
) {
}
