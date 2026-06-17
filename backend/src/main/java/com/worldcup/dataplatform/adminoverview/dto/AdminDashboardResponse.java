package com.worldcup.dataplatform.adminoverview.dto;

import com.worldcup.dataplatform.audit.dto.AuditLogResponse;
import com.worldcup.dataplatform.publication.dto.PublicationRecordResponse;
import com.worldcup.dataplatform.review.dto.ReviewTaskResponse;
import com.worldcup.dataplatform.sync.dto.SyncJobResponse;
import java.util.List;

public record AdminDashboardResponse(
        Long userId,
        String username,
        String displayName,
        List<String> roles,
        List<String> permissions,
        AdminDashboardSectionResponse<SyncJobResponse> sync,
        AdminDashboardSectionResponse<ReviewTaskResponse> review,
        AdminDashboardSectionResponse<PublicationRecordResponse> publication,
        AdminDashboardSectionResponse<AuditLogResponse> audit
) {
}
