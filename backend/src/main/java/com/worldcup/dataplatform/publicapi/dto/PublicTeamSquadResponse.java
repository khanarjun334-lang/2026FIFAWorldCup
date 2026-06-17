package com.worldcup.dataplatform.publicapi.dto;

import java.util.List;

public record PublicTeamSquadResponse(
        Long teamId,
        String formation,
        List<PublicTeamSquadPlayerResponse> starters,
        List<PublicTeamSquadPlayerResponse> substitutes
) {
}
