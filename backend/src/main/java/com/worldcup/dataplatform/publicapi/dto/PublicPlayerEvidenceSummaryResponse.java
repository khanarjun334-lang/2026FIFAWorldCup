package com.worldcup.dataplatform.publicapi.dto;

import java.math.BigDecimal;
import java.util.List;

public record PublicPlayerEvidenceSummaryResponse(
        Integer totalCount,
        List<String> coveredCategories,
        Integer conflictCount,
        BigDecimal averageReliability,
        String latestCapturedAt,
        boolean empty
) {

    public PublicPlayerEvidenceSummaryResponse {
        coveredCategories = coveredCategories == null ? List.of() : List.copyOf(coveredCategories);
    }

    public static PublicPlayerEvidenceSummaryResponse emptyState() {
        return new PublicPlayerEvidenceSummaryResponse(0, List.of(), 0, null, null, true);
    }
}
