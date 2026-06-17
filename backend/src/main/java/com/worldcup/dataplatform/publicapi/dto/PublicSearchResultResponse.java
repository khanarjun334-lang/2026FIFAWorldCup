package com.worldcup.dataplatform.publicapi.dto;

public record PublicSearchResultResponse(
        String type,
        Long id,
        String title,
        String subtitle,
        String targetUrl
) {
}
