package com.worldcup.dataplatform.publication;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.worldcup.dataplatform.approval.dto.ApprovalCreateRequest;
import com.worldcup.dataplatform.approval.dto.ApprovalDecisionRequest;
import com.worldcup.dataplatform.approval.dto.ApprovalMutationContext;
import com.worldcup.dataplatform.approval.dto.ApprovalResponse;
import com.worldcup.dataplatform.approval.service.ApprovalService;
import com.worldcup.dataplatform.audit.dto.AuditLogQuery;
import com.worldcup.dataplatform.audit.service.AuditLogService;
import com.worldcup.dataplatform.common.error.BusinessException;
import com.worldcup.dataplatform.common.error.ErrorCode;
import com.worldcup.dataplatform.common.pagination.PageResult;
import com.worldcup.dataplatform.fact.dto.FactCreateRequest;
import com.worldcup.dataplatform.fact.dto.FactMutationContext;
import com.worldcup.dataplatform.fact.dto.FactResponse;
import com.worldcup.dataplatform.fact.dto.FactStateUpdateRequest;
import com.worldcup.dataplatform.fact.service.FactService;
import com.worldcup.dataplatform.publication.dto.PublicationMutationContext;
import com.worldcup.dataplatform.publication.dto.PublicationPublishRequest;
import com.worldcup.dataplatform.publication.dto.PublicationPublishResponse;
import com.worldcup.dataplatform.publication.dto.PublicationQuery;
import com.worldcup.dataplatform.publication.dto.PublicationRecordResponse;
import com.worldcup.dataplatform.publication.dto.PublicationRollbackRequest;
import com.worldcup.dataplatform.publication.dto.PublicationRollbackResponse;
import com.worldcup.dataplatform.publication.dto.PublicationSnapshotResponse;
import com.worldcup.dataplatform.publication.service.PublicationService;
import com.worldcup.dataplatform.publicapi.dto.PublicSnapshotQuery;
import com.worldcup.dataplatform.publicapi.service.PublicSnapshotService;
import java.math.BigDecimal;
import java.util.Map;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;

@SpringBootTest
@ActiveProfiles("test")
@Sql("/sql/foundation-test-schema.sql")
class PublicationServiceTests {

    @Autowired
    private PublicationService publicationService;

    @Autowired
    private FactService factService;

    @Autowired
    private ApprovalService approvalService;

    @Autowired
    private AuditLogService auditLogService;

    @Autowired
    private PublicSnapshotService publicSnapshotService;

    private final PublicationMutationContext context = new PublicationMutationContext(
            "publisher",
            "req-publication-1",
            "trace-publication-1",
            "127.0.0.1",
            "JUnit"
    );

    @Test
    void publishesApprovedFactIntoCurrentSnapshotAndWritesAuditLog() {
        FactResponse fact = createApprovedFact("100");
        ApprovalResponse approval = createApprovedApproval("PUBLICATION", "fact", String.valueOf(fact.id()));

        PublicationPublishResponse published = publicationService.publish(
                fact.id(),
                new PublicationPublishRequest("PUB-20260613-001", approval.id(), "First public release"),
                context
        );

        assertThat(published.record().factId()).isEqualTo(fact.id());
        assertThat(published.record().publishStatus()).isEqualTo("PUBLISHED");
        assertThat(published.record().publishedVersion()).isEqualTo(1);
        assertThat(published.record().publicationBatchId()).isEqualTo("PUB-20260613-001");
        assertThat(published.record().publishedBy()).isEqualTo("publisher");
        assertThat(published.record().approvalRecordId()).isEqualTo(approval.id());
        assertThat(published.snapshot().publicationBatchId()).isEqualTo("PUB-20260613-001");
        assertThat(published.snapshot().sourceFactId()).isEqualTo(fact.id());
        assertThat(published.snapshot().sourceVersion()).isEqualTo(1);
        assertThat(published.snapshot().snapshotHash()).hasSize(64);
        assertThat(published.snapshot().isCurrent()).isTrue();
        assertThat(snapshotMap(published.snapshot())).containsEntry("entityType", "PLAYER");
        assertThat(snapshotMap(published.snapshot())).containsEntry("publishState", "PUBLISHED");
        assertThat(factService.findById(fact.id()).publishState()).isEqualTo("PUBLISHED");
        assertThat(auditLogService.findPage(new AuditLogQuery(
                "publisher",
                "publication:publish",
                "publication_record",
                String.valueOf(published.record().id()),
                1,
                10
        )).total()).isEqualTo(1);
    }

    @Test
    void listsPublicationRecordsByFactBatchStatusAndPublisher() {
        FactResponse fact = createApprovedFact("100");
        ApprovalResponse approval = createApprovedApproval("PUBLICATION", "fact", String.valueOf(fact.id()));
        publicationService.publish(
                fact.id(),
                new PublicationPublishRequest("PUB-20260613-001", approval.id(), null),
                context
        );

        PageResult<PublicationRecordResponse> page = publicationService.findPage(new PublicationQuery(
                fact.id(),
                "PUBLISHED",
                "PUB-20260613-001",
                "publisher",
                1,
                10
        ));

        assertThat(page.total()).isEqualTo(1);
        assertThat(page.list()).extracting(PublicationRecordResponse::publicationBatchId)
                .containsExactly("PUB-20260613-001");
    }

    @Test
    void cannotPublishUnapprovedFact() {
        FactResponse fact = createFact("100");
        ApprovalResponse approval = createApprovedApproval("PUBLICATION", "fact", String.valueOf(fact.id()));

        assertThatThrownBy(() -> publicationService.publish(
                fact.id(),
                new PublicationPublishRequest("PUB-20260613-001", approval.id(), null),
                context
        ))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.CONFLICT);
    }

    @Test
    void publishRequiresApprovedPublicationApproval() {
        FactResponse fact = createApprovedFact("100");
        ApprovalResponse approval = approvalService.create(
                new ApprovalCreateRequest("PUBLICATION", "fact", String.valueOf(fact.id()), "Publish verified fact"),
                approvalContext()
        );

        assertThatThrownBy(() -> publicationService.publish(
                fact.id(),
                new PublicationPublishRequest("PUB-20260613-001", approval.id(), null),
                context
        ))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.CONFLICT);
    }

    @Test
    void rollsBackCurrentSnapshotsByBatch() {
        FactResponse fact = createApprovedFact("100");
        ApprovalResponse firstApproval = createApprovedApproval("PUBLICATION", "fact", String.valueOf(fact.id()));
        publicationService.publish(
                fact.id(),
                new PublicationPublishRequest("PUB-20260613-001", firstApproval.id(), null),
                context
        );
        ApprovalResponse secondApproval = createApprovedApproval("PUBLICATION", "fact", String.valueOf(fact.id()));
        publicationService.publish(
                fact.id(),
                new PublicationPublishRequest("PUB-20260613-002", secondApproval.id(), null),
                context
        );
        assertThat(publicationService.findCurrentSnapshot("PLAYER", "100").publicationBatchId())
                .isEqualTo("PUB-20260613-002");

        ApprovalResponse rollbackApproval = createApprovedApproval(
                "ROLLBACK",
                "publication",
                "PUB-20260613-001"
        );
        PublicationRollbackResponse rollback = publicationService.rollback(
                "PUB-20260613-001",
                new PublicationRollbackRequest(rollbackApproval.id(), "Restore previous snapshot"),
                context
        );

        assertThat(rollback.publicationBatchId()).isEqualTo("PUB-20260613-001");
        assertThat(rollback.affectedSnapshotCount()).isEqualTo(1);
        assertThat(publicationService.findCurrentSnapshot("PLAYER", "100").publicationBatchId())
                .isEqualTo("PUB-20260613-001");
        assertThat(auditLogService.findPage(new AuditLogQuery(
                "publisher",
                "publication:rollback",
                "publication_batch",
                "PUB-20260613-001",
                1,
                10
        )).total()).isEqualTo(1);
    }

    @Test
    void publishesDifferentFactKeysAsConcurrentCurrentSnapshotsForSameEntity() {
        FactResponse name = createApprovedFact(
                "100",
                "name",
                Map.of("value", "Lionel Messi"),
                "hash-name-100-v1",
                "Official player name"
        );
        FactResponse currentClub = createApprovedFact(
                "100",
                "current_club",
                Map.of("value", "Inter Miami", "confidence", 0.95),
                "hash-current-club-100-v1",
                "Current club candidate"
        );

        ApprovalResponse nameApproval = createApprovedApproval("PUBLICATION", "fact", String.valueOf(name.id()));
        publicationService.publish(
                name.id(),
                new PublicationPublishRequest("PUB-20260613-NAME-001", nameApproval.id(), null),
                context
        );
        ApprovalResponse clubApproval = createApprovedApproval(
                "PUBLICATION",
                "fact",
                String.valueOf(currentClub.id())
        );
        publicationService.publish(
                currentClub.id(),
                new PublicationPublishRequest("PUB-20260613-CLUB-001", clubApproval.id(), null),
                context
        );

        PageResult<com.worldcup.dataplatform.publicapi.dto.PublicSnapshotResponse> page =
                publicSnapshotService.findCurrentPage(new PublicSnapshotQuery("PLAYER", "100", 1, 10));

        assertThat(page.total()).isEqualTo(2);
        assertThat(page.list()).extracting(snapshot -> publicSnapshotMap(snapshot).get("factKey"))
                .containsExactlyInAnyOrder("name", "current_club");
    }

    @Test
    void publishesDifferentFactKeysInSameBatchForSameEntity() {
        FactResponse name = createApprovedFact(
                "100",
                "name",
                Map.of("value", "Lionel Messi"),
                "hash-name-same-batch-100-v1",
                "Official player name"
        );
        FactResponse currentClub = createApprovedFact(
                "100",
                "current_club",
                Map.of("value", "Inter Miami", "confidence", 0.95),
                "hash-current-club-same-batch-100-v1",
                "Current club candidate"
        );

        publishApprovedFact(name, "PUB-20260613-PLAYER-100");
        publishApprovedFact(currentClub, "PUB-20260613-PLAYER-100");

        PageResult<com.worldcup.dataplatform.publicapi.dto.PublicSnapshotResponse> page =
                publicSnapshotService.findCurrentPage(new PublicSnapshotQuery("PLAYER", "100", 1, 10));

        assertThat(page.total()).isEqualTo(2);
        assertThat(page.list()).extracting(com.worldcup.dataplatform.publicapi.dto.PublicSnapshotResponse::publicationBatchId)
                .containsOnly("PUB-20260613-PLAYER-100");
        assertThat(page.list()).extracting(snapshot -> publicSnapshotMap(snapshot).get("factKey"))
                .containsExactlyInAnyOrder("name", "current_club");
    }

    @Test
    void publishingNewVersionReplacesOnlySameFactKey() {
        FactResponse nameV1 = createApprovedFact(
                "100",
                "name",
                Map.of("value", "Lionel Messi"),
                "hash-name-100-v1",
                "Official player name"
        );
        FactResponse currentClub = createApprovedFact(
                "100",
                "current_club",
                Map.of("value", "Inter Miami", "confidence", 0.95),
                "hash-current-club-100-v1",
                "Current club candidate"
        );
        FactResponse nameV2 = createApprovedFact(
                "100",
                "name",
                Map.of("value", "Lionel Andres Messi"),
                "hash-name-100-v2",
                "Official player full name"
        );

        publishApprovedFact(nameV1, "PUB-20260613-NAME-001");
        publishApprovedFact(currentClub, "PUB-20260613-CLUB-001");
        publishApprovedFact(nameV2, "PUB-20260613-NAME-002");

        PageResult<com.worldcup.dataplatform.publicapi.dto.PublicSnapshotResponse> page =
                publicSnapshotService.findCurrentPage(new PublicSnapshotQuery("PLAYER", "100", 1, 10));
        Map<Object, String> batchByFactKey = page.list().stream()
                .collect(Collectors.toMap(
                        snapshot -> publicSnapshotMap(snapshot).get("factKey"),
                        com.worldcup.dataplatform.publicapi.dto.PublicSnapshotResponse::publicationBatchId
                ));

        assertThat(page.total()).isEqualTo(2);
        assertThat(batchByFactKey).containsEntry("name", "PUB-20260613-NAME-002");
        assertThat(batchByFactKey).containsEntry("current_club", "PUB-20260613-CLUB-001");
        assertThat(page.list()).extracting(com.worldcup.dataplatform.publicapi.dto.PublicSnapshotResponse::publicationBatchId)
                .doesNotContain("PUB-20260613-NAME-001");
    }

    @Test
    void rollbackBatchWithMultipleFactKeysRestoresThoseFactsOnly() {
        FactResponse nameV1 = createApprovedFact(
                "100",
                "name",
                Map.of("value", "Lionel Messi"),
                "hash-rollback-name-100-v1",
                "Official player name"
        );
        FactResponse currentClubV1 = createApprovedFact(
                "100",
                "current_club",
                Map.of("value", "Inter Miami", "confidence", 0.95),
                "hash-rollback-club-100-v1",
                "Current club candidate"
        );
        FactResponse nameV2 = createApprovedFact(
                "100",
                "name",
                Map.of("value", "Lionel Andres Messi"),
                "hash-rollback-name-100-v2",
                "Official player full name"
        );

        publishApprovedFact(nameV1, "PUB-20260613-PLAYER-100-V1");
        publishApprovedFact(currentClubV1, "PUB-20260613-PLAYER-100-V1");
        publishApprovedFact(nameV2, "PUB-20260613-PLAYER-100-NAME-V2");

        ApprovalResponse rollbackApproval = createApprovedApproval(
                "ROLLBACK",
                "publication",
                "PUB-20260613-PLAYER-100-V1"
        );
        PublicationRollbackResponse rollback = publicationService.rollback(
                "PUB-20260613-PLAYER-100-V1",
                new PublicationRollbackRequest(rollbackApproval.id(), "Restore first entity batch"),
                context
        );

        PageResult<com.worldcup.dataplatform.publicapi.dto.PublicSnapshotResponse> page =
                publicSnapshotService.findCurrentPage(new PublicSnapshotQuery("PLAYER", "100", 1, 10));
        Map<Object, String> batchByFactKey = page.list().stream()
                .collect(Collectors.toMap(
                        snapshot -> publicSnapshotMap(snapshot).get("factKey"),
                        com.worldcup.dataplatform.publicapi.dto.PublicSnapshotResponse::publicationBatchId
                ));

        assertThat(rollback.affectedSnapshotCount()).isEqualTo(2);
        assertThat(page.total()).isEqualTo(2);
        assertThat(batchByFactKey).containsEntry("name", "PUB-20260613-PLAYER-100-V1");
        assertThat(batchByFactKey).containsEntry("current_club", "PUB-20260613-PLAYER-100-V1");
    }

    @Test
    void missingRollbackBatchReturnsNotFound() {
        ApprovalResponse rollbackApproval = createApprovedApproval("ROLLBACK", "publication", "PUB-MISSING");

        assertThatThrownBy(() -> publicationService.rollback(
                "PUB-MISSING",
                new PublicationRollbackRequest(rollbackApproval.id(), "Missing batch"),
                context
        ))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.NOT_FOUND);
    }

    private FactResponse createApprovedFact(String entityId) {
        FactResponse fact = createFact(entityId);
        return factService.updateState(
                fact.id(),
                new FactStateUpdateRequest("APPROVED", null, "Verified by official source"),
                factContext()
        );
    }

    private FactResponse createApprovedFact(
            String entityId,
            String factKey,
            Map<String, Object> valueJson,
            String sourceHash,
            String summary
    ) {
        FactResponse fact = createFact(entityId, factKey, valueJson, sourceHash, summary);
        return factService.updateState(
                fact.id(),
                new FactStateUpdateRequest("APPROVED", null, "Verified by official source"),
                factContext()
        );
    }

    private FactResponse createFact(String entityId) {
        return createFact(
                entityId,
                "current_club",
                Map.of("value", "Manchester City", "confidence", 0.92),
                "hash-current-club-" + entityId,
                "Current club candidate"
        );
    }

    private FactResponse createFact(
            String entityId,
            String factKey,
            Map<String, Object> valueJson,
            String sourceHash,
            String summary
    ) {
        return factService.create(new FactCreateRequest(
                "PLAYER",
                entityId,
                factKey,
                "OBJECT",
                valueJson,
                null,
                sourceHash,
                new BigDecimal("0.92"),
                summary
        ), factContext());
    }

    private void publishApprovedFact(FactResponse fact, String publicationBatchId) {
        ApprovalResponse approval = createApprovedApproval("PUBLICATION", "fact", String.valueOf(fact.id()));
        publicationService.publish(
                fact.id(),
                new PublicationPublishRequest(publicationBatchId, approval.id(), null),
                context
        );
    }

    private ApprovalResponse createApprovedApproval(String approvalType, String targetType, String targetId) {
        ApprovalResponse approval = approvalService.create(
                new ApprovalCreateRequest(approvalType, targetType, targetId, "Approved publication operation"),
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
                context.actor(),
                context.requestId(),
                context.traceId(),
                context.ipAddress(),
                context.userAgent()
        );
    }

    private ApprovalMutationContext approvalContext() {
        return new ApprovalMutationContext(
                context.actor(),
                context.requestId(),
                context.traceId(),
                context.ipAddress(),
                context.userAgent()
        );
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> snapshotMap(PublicationSnapshotResponse snapshot) {
        return (Map<String, Object>) snapshot.snapshotJson();
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> publicSnapshotMap(
            com.worldcup.dataplatform.publicapi.dto.PublicSnapshotResponse snapshot
    ) {
        return (Map<String, Object>) snapshot.snapshotJson();
    }
}
