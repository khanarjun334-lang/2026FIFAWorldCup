package com.worldcup.dataplatform.source.dto;

import com.worldcup.dataplatform.source.model.EvidenceSource;
import java.time.LocalDateTime;

public record SourceResponse(
        Long id,
        String name,
        String type,
        String baseUrl,
        Integer authorityLevel,
        Boolean enabled,
        String notes,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {

    public static SourceResponse from(EvidenceSource source) {
        return new SourceResponse(
                source.getId(),
                source.getName(),
                source.getType(),
                source.getBaseUrl(),
                source.getAuthorityLevel(),
                source.getEnabled(),
                source.getNotes(),
                source.getCreatedAt(),
                source.getUpdatedAt()
        );
    }
}
