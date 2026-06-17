package com.worldcup.dataplatform.adminentity.dto;

public record AdminEntityQuery(
        String entityType,
        String keyword,
        Integer page,
        Integer pageSize
) {
}
