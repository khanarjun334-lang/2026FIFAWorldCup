package com.worldcup.dataplatform.publicapi.dto;

public record PublicMatchQuery(
        Long competitionId,
        Long teamId,
        String status,
        Integer page,
        Integer pageSize
) {
}
