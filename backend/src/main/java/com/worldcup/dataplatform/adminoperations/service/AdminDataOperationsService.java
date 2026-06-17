package com.worldcup.dataplatform.adminoperations.service;

import com.worldcup.dataplatform.adminoperations.dto.AdminDataOperationsOverviewResponse;
import com.worldcup.dataplatform.adminoperations.dto.AdminDataOperationsSourceSectionResponse;
import com.worldcup.dataplatform.adminoperations.dto.AdminDataOperationsStatusSectionResponse;
import com.worldcup.dataplatform.auth.dto.CurrentAdminUserResponse;
import com.worldcup.dataplatform.common.error.BusinessException;
import com.worldcup.dataplatform.common.error.ErrorCode;
import com.worldcup.dataplatform.common.pagination.PageResult;
import com.worldcup.dataplatform.review.dto.ReviewTaskQuery;
import com.worldcup.dataplatform.review.dto.ReviewTaskResponse;
import com.worldcup.dataplatform.review.service.ReviewTaskService;
import com.worldcup.dataplatform.source.dto.SourceQuery;
import com.worldcup.dataplatform.source.dto.SourceResponse;
import com.worldcup.dataplatform.source.service.SourceService;
import com.worldcup.dataplatform.sync.dto.SyncJobQuery;
import com.worldcup.dataplatform.sync.dto.SyncJobResponse;
import com.worldcup.dataplatform.sync.service.SyncJobService;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

@Service
public class AdminDataOperationsService {

    private static final String SUPER_ADMIN = "SUPER_ADMIN";
    private static final String SOURCE_READ = "source:read";
    private static final String SYNC_READ = "sync:read";
    private static final String REVIEW_READ = "review:read";
    private static final int RECENT_LIMIT = 5;

    private final SourceService sourceService;
    private final SyncJobService syncJobService;
    private final ReviewTaskService reviewTaskService;

    public AdminDataOperationsService(
            SourceService sourceService,
            SyncJobService syncJobService,
            ReviewTaskService reviewTaskService
    ) {
        this.sourceService = sourceService;
        this.syncJobService = syncJobService;
        this.reviewTaskService = reviewTaskService;
    }

    public AdminDataOperationsOverviewResponse overview(CurrentAdminUserResponse currentUser) {
        if (currentUser == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "missing access token");
        }
        return new AdminDataOperationsOverviewResponse(
                currentUser.id(),
                currentUser.username(),
                currentUser.displayName(),
                safeList(currentUser.roles()),
                safeList(currentUser.permissions()),
                sourceSection(currentUser),
                syncSection(currentUser),
                reviewSection(currentUser)
        );
    }

    private AdminDataOperationsSourceSectionResponse sourceSection(CurrentAdminUserResponse user) {
        if (!hasPermission(user, SOURCE_READ)) {
            return new AdminDataOperationsSourceSectionResponse(
                    false,
                    SOURCE_READ,
                    0,
                    0,
                    0,
                    Map.of(),
                    List.of()
            );
        }

        PageResult<SourceResponse> recent = sourceService.findPage(new SourceQuery(null, null, null, 1, RECENT_LIMIT));
        Map<String, Long> typeCounts = new LinkedHashMap<>();
        for (String type : List.of("OFFICIAL", "MEDIA", "DATABASE")) {
            typeCounts.put(type, sourceService.findPage(new SourceQuery(type, null, null, 1, 1)).total());
        }

        return new AdminDataOperationsSourceSectionResponse(
                true,
                SOURCE_READ,
                recent.total(),
                sourceService.findPage(new SourceQuery(null, true, null, 1, 1)).total(),
                sourceService.findPage(new SourceQuery(null, false, null, 1, 1)).total(),
                typeCounts,
                recent.list()
        );
    }

    private AdminDataOperationsStatusSectionResponse syncSection(CurrentAdminUserResponse user) {
        if (!hasPermission(user, SYNC_READ)) {
            return unavailableStatusSection(SYNC_READ);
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

        return new AdminDataOperationsStatusSectionResponse(
                true,
                SYNC_READ,
                recent.total(),
                statusCounts,
                recent.list()
        );
    }

    private AdminDataOperationsStatusSectionResponse reviewSection(CurrentAdminUserResponse user) {
        if (!hasPermission(user, REVIEW_READ)) {
            return unavailableStatusSection(REVIEW_READ);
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

        return new AdminDataOperationsStatusSectionResponse(
                true,
                REVIEW_READ,
                recent.total(),
                statusCounts,
                recent.list()
        );
    }

    private AdminDataOperationsStatusSectionResponse unavailableStatusSection(String requiredPermission) {
        return new AdminDataOperationsStatusSectionResponse(
                false,
                requiredPermission,
                0,
                Map.of(),
                List.of()
        );
    }

    private boolean hasPermission(CurrentAdminUserResponse user, String permission) {
        return user.roles() != null && user.roles().contains(SUPER_ADMIN)
                || user.permissions() != null && user.permissions().contains(permission);
    }

    private List<String> safeList(List<String> values) {
        return values == null ? List.of() : List.copyOf(values);
    }
}
