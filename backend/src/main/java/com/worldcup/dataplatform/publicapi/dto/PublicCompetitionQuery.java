package com.worldcup.dataplatform.publicapi.dto;

public record PublicCompetitionQuery(
        String type,
        String status,
        String season,
        Integer page,
        Integer pageSize
) {
}
