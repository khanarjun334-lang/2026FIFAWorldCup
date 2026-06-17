package com.worldcup.dataplatform.adminoperations.dto;

import com.worldcup.dataplatform.source.dto.SourceResponse;
import java.util.List;
import java.util.Map;

public record AdminDataOperationsSourceSectionResponse(
        boolean available,
        String requiredPermission,
        long total,
        long enabledCount,
        long disabledCount,
        Map<String, Long> typeCounts,
        List<SourceResponse> recent
) {
}
