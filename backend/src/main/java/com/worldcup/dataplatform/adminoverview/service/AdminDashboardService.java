package com.worldcup.dataplatform.adminoverview.service;

import com.worldcup.dataplatform.adminoverview.dto.AdminDashboardResponse;
import com.worldcup.dataplatform.adminoverview.dto.AdminDashboardSectionResponse;
import com.worldcup.dataplatform.audit.dto.AuditLogQuery;
import com.worldcup.dataplatform.audit.dto.AuditLogResponse;
import com.worldcup.dataplatform.audit.service.AuditLogService;
import com.worldcup.dataplatform.auth.dto.CurrentAdminUserResponse;
import com.worldcup.dataplatform.common.error.BusinessException;
import com.worldcup.dataplatform.common.error.ErrorCode;
import com.worldcup.dataplatform.common.pagination.PageResult;
import com.worldcup.dataplatform.publication.dto.PublicationQuery;
import com.worldcup.dataplatform.publication.dto.PublicationRecordResponse;
import com.worldcup.dataplatform.publication.service.PublicationService;
import com.worldcup.dataplatform.review.dto.ReviewTaskQuery;
import com.worldcup.dataplatform.review.dto.ReviewTaskResponse;
import com.worldcup.dataplatform.review.service.ReviewTaskService;
import com.worldcup.dataplatform.sync.dto.SyncJobQuery;
import com.worldcup.dataplatform.sync.dto.SyncJobResponse;
import com.worldcup.dataplatform.sync.service.SyncJobService;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class AdminDashboardService {

    private static final String SUPER_ADMIN = "SUPER_ADMIN";
    private static final String SYNC_READ = "sync:read";
    private static final String REVIEW_READ = "review:read";
    private static final String PUBLICATION_READ = "publication:read";
    private static final String AUDIT_READ = "audit:read";
    private static final int RECENT_LIMIT = 5;

    private final SyncJobService syncJobService;
    private final ReviewTaskService reviewTaskService;
    private final PublicationService publicationService;
    private final AuditLogService auditLogService;

    public AdminDashboardService(
            SyncJobService syncJobService,
            ReviewTaskService reviewTaskService,
            PublicationService publicationService,
            AuditLogService auditLogService
    ) {
        this.syncJobService = syncJobService;
        this.reviewTaskService = reviewTaskService;
        this.publicationService = publicationService;
        this.auditLogService = auditLogService;
    }

    public AdminDashboardResponse overview(CurrentAdminUserResponse currentUser) {
        if (currentUser == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "missing access token");
        }

        return new AdminDashboardResponse(
                currentUser.id(),
                currentUser.username(),
                currentUser.displayName(),
                safeList(currentUser.roles()),
                safeList(currentUser.permissions()),
                syncSection(currentUser),
                reviewSection(currentUser),
                publicationSection(currentUser),
                auditSection(currentUser)
        );
    }

    private AdminDashboardSectionResponse<SyncJobResponse> syncSection(CurrentAdminUserResponse user) {
        if (!hasPermission(user, SYNC_READ)) {
            return unavailable(SYNC_READ);
        }
        PageResult<SyncJobResponse> recent = syncJobService.findPage(new SyncJobQuery(
                null,
                null,
                null,
                null,
                1,
                RECENT_LIMIT
        ));
        Map<String, Long> statusCounts = new LinkedHashMap<>();
        for (String status : List.of("PENDING", "RUNNING", "SUCCESS", "FAILED", "DEAD_LETTER")) {
            statusCounts.put(status, syncJobService.findPage(new SyncJobQuery(
                    null,
                    null,
                    null,
                    status,
                    1,
                    1
            )).total());
        }
        return available(SYNC_READ, recent, statusCounts);
    }

    private AdminDashboardSectionResponse<ReviewTaskResponse> reviewSection(CurrentAdminUserResponse user) {
        if (!hasPermission(user, REVIEW_READ)) {
            return unavailable(REVIEW_READ);
        }
        PageResult<ReviewTaskResponse> recent = reviewTaskService.findPage(new ReviewTaskQuery(
                null,
                null,
                null,
                null,
                1,
                RECENT_LIMIT
        ));
        Map<String, Long> statusCounts = new LinkedHashMap<>();
        for (String status : List.of("PENDING", "NEEDS_EVIDENCE", "APPROVED", "REJECTED")) {
            statusCounts.put(status, reviewTaskService.findPage(new ReviewTaskQuery(
                    null,
                    null,
                    status,
                    null,
                    1,
                    1
            )).total());
        }
        return available(REVIEW_READ, recent, statusCounts);
    }

    private AdminDashboardSectionResponse<PublicationRecordResponse> publicationSection(CurrentAdminUserResponse user) {
        if (!hasPermission(user, PUBLICATION_READ)) {
            return unavailable(PUBLICATION_READ);
        }
        PageResult<PublicationRecordResponse> recent = publicationService.findPage(new PublicationQuery(
                null,
                null,
                null,
                null,
                1,
                RECENT_LIMIT
        ));
        Map<String, Long> statusCounts = new LinkedHashMap<>();
        for (String status : List.of("PUBLISHED", "ROLLED_BACK")) {
            statusCounts.put(status, publicationService.findPage(new PublicationQuery(
                    null,
                    status,
                    null,
                    null,
                    1,
                    1
            )).total());
        }
        return available(PUBLICATION_READ, recent, statusCounts);
    }

    private AdminDashboardSectionResponse<AuditLogResponse> auditSection(CurrentAdminUserResponse user) {
        if (!hasPermission(user, AUDIT_READ)) {
            return unavailable(AUDIT_READ);
        }
        PageResult<AuditLogResponse> recent = auditLogService.findPage(new AuditLogQuery(
                null,
                null,
                null,
                null,
                1,
                RECENT_LIMIT
        ));
        return available(AUDIT_READ, recent, Map.of());
    }

    private boolean hasPermission(CurrentAdminUserResponse user, String permission) {
        return user.roles() != null && user.roles().contains(SUPER_ADMIN)
                || user.permissions() != null && user.permissions().contains(permission);
    }

    private <T> AdminDashboardSectionResponse<T> available(
            String requiredPermission,
            PageResult<T> recent,
            Map<String, Long> statusCounts
    ) {
        return new AdminDashboardSectionResponse<>(
                true,
                requiredPermission,
                recent.total(),
                statusCounts,
                recent.list()
        );
    }

    private <T> AdminDashboardSectionResponse<T> unavailable(String requiredPermission) {
        return new AdminDashboardSectionResponse<>(
                false,
                requiredPermission,
                0,
                Map.of(),
                List.of()
        );
    }

    private List<String> safeList(List<String> values) {
        return values == null ? List.of() : List.copyOf(values);
    }
}
