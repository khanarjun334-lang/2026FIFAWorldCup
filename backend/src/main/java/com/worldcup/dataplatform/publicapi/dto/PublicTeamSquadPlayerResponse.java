package com.worldcup.dataplatform.publicapi.dto;

import java.math.BigDecimal;

public record PublicTeamSquadPlayerResponse(
        Long playerId,
        String name,
        String position,
        Integer shirtNumber,
        BigDecimal profileScore
) {
}
