package com.worldcup.dataplatform.source.dto;

public record SourceQuery(
        String type,
        Boolean enabled,
        String keyword,
        Integer page,
        Integer pageSize
) {
}
