package com.worldcup.dataplatform.publicapi.dto;

import java.math.BigDecimal;
import java.util.List;

public record PublicPlayerResponse(
        Long id,
        String name,
        String country,
        String position,
        String currentClub,
        BigDecimal marketValue,
        String marketValueCurrency,
        String injuryStatus,
        PublicPlayerProfileResponse profile,
        List<String> roleTags,
        List<PublicPlayerCapabilityMetricResponse> capabilityMetrics,
        PublicPlayerEvidenceSummaryResponse evidenceSummary
) {

    public PublicPlayerResponse {
        profile = profile == null ? PublicPlayerProfileResponse.emptyState() : profile;
        roleTags = roleTags == null ? List.of() : List.copyOf(roleTags);
        capabilityMetrics = capabilityMetrics == null ? List.of() : List.copyOf(capabilityMetrics);
        evidenceSummary = evidenceSummary == null ? PublicPlayerEvidenceSummaryResponse.emptyState() : evidenceSummary;
    }
}
