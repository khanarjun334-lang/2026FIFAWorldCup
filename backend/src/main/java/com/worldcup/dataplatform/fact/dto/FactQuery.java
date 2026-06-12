package com.worldcup.dataplatform.fact.dto;

public record FactQuery(
        String entityType,
        String entityId,
        String factKey,
        String reviewState,
        String publishState,
        String keyword,
        Integer page,
        Integer pageSize
) {
}
