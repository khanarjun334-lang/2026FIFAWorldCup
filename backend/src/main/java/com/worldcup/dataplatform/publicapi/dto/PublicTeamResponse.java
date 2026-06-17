package com.worldcup.dataplatform.publicapi.dto;

public record PublicTeamResponse(
        Long id,
        Long competitionId,
        String name,
        String country,
        String coachName,
        String formation,
        String publishStatus
) {
}
