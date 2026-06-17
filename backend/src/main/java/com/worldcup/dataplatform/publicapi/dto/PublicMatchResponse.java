package com.worldcup.dataplatform.publicapi.dto;

public record PublicMatchResponse(
        Long id,
        Long competitionId,
        Long homeTeamId,
        Long awayTeamId,
        String homeTeamName,
        String awayTeamName,
        String matchTime,
        String venue,
        String stageName,
        String status,
        String score,
        Object keyEvents
) {
}
