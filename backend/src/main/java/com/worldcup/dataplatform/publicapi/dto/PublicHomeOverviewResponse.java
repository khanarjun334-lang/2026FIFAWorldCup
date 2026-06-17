package com.worldcup.dataplatform.publicapi.dto;

import java.util.List;

public record PublicHomeOverviewResponse(
        List<PublicHomeMetricResponse> metrics,
        List<PublicCompetitionResponse> competitions,
        List<PublicMatchResponse> featuredMatches,
        List<PublicSearchResultResponse> searchSuggestions
) {
}
