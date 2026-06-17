package com.worldcup.dataplatform.projection.dto;

import java.time.LocalDateTime;
import java.util.List;

public record ProjectionIntegrityResponse(
        LocalDateTime checkedAt,
        int issueCount,
        List<ProjectionIntegrityIssueResponse> issues
) {
}
