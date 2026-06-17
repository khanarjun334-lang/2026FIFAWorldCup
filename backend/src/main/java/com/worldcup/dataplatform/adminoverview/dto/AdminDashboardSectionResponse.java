package com.worldcup.dataplatform.adminoverview.dto;

import java.util.List;
import java.util.Map;

public record AdminDashboardSectionResponse<T>(
        boolean available,
        String requiredPermission,
        long total,
        Map<String, Long> statusCounts,
        List<T> recent
) {
}
