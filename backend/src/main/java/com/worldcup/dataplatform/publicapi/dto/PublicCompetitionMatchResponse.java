package com.worldcup.dataplatform.publicapi.dto;

public record PublicCompetitionMatchResponse(
        Long id,
        Long competitionId,
        Long homeTeamId,
        Long awayTeamId,
        String matchTime,
        String stageName,
        String status,
        String venue,
        String score
) {
}
