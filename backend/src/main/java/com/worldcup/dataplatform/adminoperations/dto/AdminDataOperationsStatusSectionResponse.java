package com.worldcup.dataplatform.adminoperations.dto;

import java.util.List;
import java.util.Map;

public record AdminDataOperationsStatusSectionResponse(
        boolean available,
        String requiredPermission,
        long total,
        Map<String, Long> statusCounts,
        List<?> recent
) {
}
