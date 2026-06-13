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
import java.math.BigDecimal;
import java.util.Map;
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

    private FactResponse createFact(String entityId) {
        return factService.create(new FactCreateRequest(
                "PLAYER",
                entityId,
                "current_club",
                "OBJECT",
                Map.of("value", "Manchester City", "confidence", 0.92),
                null,
                "hash-current-club-" + entityId,
                new BigDecimal("0.92"),
                "Current club candidate"
        ), factContext());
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
}
