package com.worldcup.dataplatform.publicapi;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.worldcup.dataplatform.approval.dto.ApprovalCreateRequest;
import com.worldcup.dataplatform.approval.dto.ApprovalDecisionRequest;
import com.worldcup.dataplatform.approval.dto.ApprovalMutationContext;
import com.worldcup.dataplatform.approval.dto.ApprovalResponse;
import com.worldcup.dataplatform.approval.service.ApprovalService;
import com.worldcup.dataplatform.common.error.BusinessException;
import com.worldcup.dataplatform.common.error.ErrorCode;
import com.worldcup.dataplatform.common.pagination.PageResult;
import com.worldcup.dataplatform.fact.dto.FactCreateRequest;
import com.worldcup.dataplatform.fact.dto.FactMutationContext;
import com.worldcup.dataplatform.fact.dto.FactResponse;
import com.worldcup.dataplatform.fact.dto.FactStateUpdateRequest;
import com.worldcup.dataplatform.fact.service.FactService;
import com.worldcup.dataplatform.publicapi.dto.PublicEntitySnapshotResponse;
import com.worldcup.dataplatform.publicapi.dto.PublicSnapshotQuery;
import com.worldcup.dataplatform.publicapi.dto.PublicSnapshotResponse;
import com.worldcup.dataplatform.publicapi.service.PublicSnapshotService;
import com.worldcup.dataplatform.publication.dto.PublicationMutationContext;
import com.worldcup.dataplatform.publication.dto.PublicationPublishRequest;
import com.worldcup.dataplatform.publication.service.PublicationService;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;

@SpringBootTest
@ActiveProfiles("test")
@Sql("/sql/foundation-test-schema.sql")
class PublicSnapshotServiceTests {

    @Autowired
    private PublicSnapshotService publicSnapshotService;

    @Autowired
    private PublicationService publicationService;

    @Autowired
    private FactService factService;

    @Autowired
    private ApprovalService approvalService;

    private final PublicationMutationContext publicationContext = new PublicationMutationContext(
            "publisher",
            "req-public-snapshot-1",
            "trace-public-snapshot-1",
            "127.0.0.1",
            "JUnit"
    );

    @Test
    void findsCurrentEntitySnapshotByEntity() {
        FactResponse name = createApprovedFact(
                "100",
                "name",
                Map.of("value", "Lionel Messi"),
                "hash-public-snapshot-detail-name-100-v1",
                "Official player name"
        );
        FactResponse currentClub = createApprovedFact(
                "100",
                "current_club",
                Map.of("value", "Inter Miami", "confidence", 0.95),
                "hash-public-snapshot-detail-club-100-v1",
                "Current club candidate"
        );
        publish(name, "PUB-20260613-NAME-001");
        publish(currentClub, "PUB-20260613-CLUB-001");

        PublicEntitySnapshotResponse snapshot = publicSnapshotService.findCurrent("PLAYER", "100");

        assertThat(snapshot.entityType()).isEqualTo("PLAYER");
        assertThat(snapshot.entityId()).isEqualTo("100");
        assertThat(snapshot.updatedAt()).isNotNull();
        assertThat(snapshot.snapshots()).hasSize(2);
        assertThat(snapshot.facts()).containsOnlyKeys("name", "current_club");
        assertThat(entityFact(snapshot, "name")).containsEntry("factKey", "name");
        assertThat(entityFact(snapshot, "current_club")).containsEntry("factKey", "current_club");
    }

    @Test
    void findsCurrentFactSnapshotsByEntity() {
        FactResponse name = createApprovedFact(
                "100",
                "name",
                Map.of("value", "Lionel Messi"),
                "hash-public-snapshot-name-100-v1",
                "Official player name"
        );
        FactResponse currentClub = createApprovedFact(
                "100",
                "current_club",
                Map.of("value", "Inter Miami", "confidence", 0.95),
                "hash-public-snapshot-club-100-v1",
                "Current club candidate"
        );
        publish(name, "PUB-20260613-NAME-001");
        publish(currentClub, "PUB-20260613-CLUB-001");

        List<PublicSnapshotResponse> snapshots = publicSnapshotService.findCurrentByEntity("PLAYER", "100");

        assertThat(snapshots).hasSize(2);
        assertThat(snapshots).extracting(snapshot -> snapshotMap(snapshot).get("factKey"))
                .containsExactlyInAnyOrder("name", "current_club");
        assertThat(snapshots).extracting(PublicSnapshotResponse::publicationBatchId)
                .containsExactlyInAnyOrder("PUB-20260613-NAME-001", "PUB-20260613-CLUB-001");
    }

    @Test
    void listsOnlyCurrentSnapshotsByEntityType() {
        FactResponse first = createApprovedFact("100");
        publish(first, "PUB-20260613-001");
        publish(first, "PUB-20260613-002");
        FactResponse second = createApprovedFact("101");
        publish(second, "PUB-20260613-003");

        PageResult<PublicSnapshotResponse> page = publicSnapshotService.findCurrentPage(new PublicSnapshotQuery(
                "PLAYER",
                null,
                1,
                10
        ));

        assertThat(page.total()).isEqualTo(2);
        assertThat(page.list()).extracting(PublicSnapshotResponse::publicationBatchId)
                .containsExactly("PUB-20260613-003", "PUB-20260613-002");
    }

    @Test
    void filtersCurrentSnapshotsByKeyword() {
        FactResponse player = createApprovedFact("100");
        publish(player, "PUB-20260613-001");
        FactResponse team = createApprovedFact("TEAM-ARG");
        publish(team, "PUB-20260613-002");

        PageResult<PublicSnapshotResponse> page = publicSnapshotService.findCurrentPage(new PublicSnapshotQuery(
                null,
                "ARG",
                1,
                10
        ));

        assertThat(page.total()).isEqualTo(1);
        assertThat(page.list()).extracting(PublicSnapshotResponse::entityId).containsExactly("TEAM-ARG");
    }

    @Test
    void missingCurrentSnapshotReturnsNotFound() {
        assertThatThrownBy(() -> publicSnapshotService.findCurrent("PLAYER", "404"))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.NOT_FOUND);
    }

    private void publish(FactResponse fact, String publicationBatchId) {
        ApprovalResponse approval = createApprovedApproval("PUBLICATION", "fact", String.valueOf(fact.id()));
        publicationService.publish(
                fact.id(),
                new PublicationPublishRequest(publicationBatchId, approval.id(), "Publish for public API test"),
                publicationContext
        );
    }

    private FactResponse createApprovedFact(String entityId) {
        return createApprovedFact(
                entityId,
                "current_club",
                Map.of("value", "Manchester City", "confidence", 0.92),
                "hash-public-snapshot-" + entityId + "-current-club",
                "Current club candidate"
        );
    }

    private FactResponse createApprovedFact(
            String entityId,
            String factKey,
            Map<String, Object> valueJson,
            String sourceHash,
            String summary
    ) {
        FactResponse fact = factService.create(new FactCreateRequest(
                entityId.startsWith("TEAM") ? "TEAM" : "PLAYER",
                entityId,
                factKey,
                "OBJECT",
                valueJson,
                null,
                sourceHash,
                new BigDecimal("0.92"),
                summary
        ), factContext());
        return factService.updateState(
                fact.id(),
                new FactStateUpdateRequest("APPROVED", null, "Verified by official source"),
                factContext()
        );
    }

    private ApprovalResponse createApprovedApproval(String approvalType, String targetType, String targetId) {
        ApprovalResponse approval = approvalService.create(
                new ApprovalCreateRequest(approvalType, targetType, targetId, "Approved public snapshot operation"),
                approvalContext()
        );
        return approvalService.approve(
                approval.id(),
                new ApprovalDecisionRequest("Approved"),
                approvalContext()
        );
    }

    private FactMutationContext factContext() {
        return new FactMutationContext(
                publicationContext.actor(),
                publicationContext.requestId(),
                publicationContext.traceId(),
                publicationContext.ipAddress(),
                publicationContext.userAgent()
        );
    }

    private ApprovalMutationContext approvalContext() {
        return new ApprovalMutationContext(
                publicationContext.actor(),
                publicationContext.requestId(),
                publicationContext.traceId(),
                publicationContext.ipAddress(),
                publicationContext.userAgent()
        );
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> snapshotMap(PublicSnapshotResponse snapshot) {
        return (Map<String, Object>) snapshot.snapshotJson();
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> entityFact(PublicEntitySnapshotResponse snapshot, String factKey) {
        return (Map<String, Object>) snapshot.facts().get(factKey);
    }
}
