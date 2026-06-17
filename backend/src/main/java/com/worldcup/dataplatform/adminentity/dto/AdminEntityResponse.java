package com.worldcup.dataplatform.adminentity.dto;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public record AdminEntityResponse(
        String entityType,
        String entityId,
        String displayName,
        String reviewState,
        String publishState,
        Map<String, Object> fields,
        List<AdminEntityFactResponse> facts,
        LocalDateTime updatedAt
) {

    public AdminEntityResponse {
        fields = fields == null ? Map.of() : Map.copyOf(fields);
        facts = facts == null ? List.of() : List.copyOf(facts);
    }
}
