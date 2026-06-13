package com.worldcup.dataplatform.publicapi.dto;

import java.math.BigDecimal;

public record PublicPlayerResponse(
        Long id,
        String name,
        String country,
        String position,
        String currentClub,
        BigDecimal marketValue,
        String marketValueCurrency,
        String injuryStatus
) {
}
