package com.worldcup.dataplatform.publicapi.dto;

public record PublicTeamScheduleMatchResponse(
        Long matchId,
        Long competitionId,
        Long opponentTeamId,
        String opponentName,
        String homeAway,
        String matchTime,
        String stageName,
        String status
) {
}
