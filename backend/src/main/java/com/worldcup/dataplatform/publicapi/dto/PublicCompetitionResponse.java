package com.worldcup.dataplatform.publicapi.dto;

public record PublicCompetitionResponse(
        Long id,
        String name,
        String type,
        String season,
        String hostRegion,
        String status,
        Object stageConfig
) {
}
