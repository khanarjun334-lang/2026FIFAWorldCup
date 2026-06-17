package com.worldcup.dataplatform.adminoperations.dto;

import java.util.List;

public record AdminDataOperationsOverviewResponse(
        Long userId,
        String username,
        String displayName,
        List<String> roles,
        List<String> permissions,
        AdminDataOperationsSourceSectionResponse sources,
        AdminDataOperationsStatusSectionResponse sync,
        AdminDataOperationsStatusSectionResponse review
) {
}
