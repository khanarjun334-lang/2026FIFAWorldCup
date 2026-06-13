package com.worldcup.dataplatform.review;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.worldcup.dataplatform.audit.dto.AuditLogQuery;
import com.worldcup.dataplatform.audit.service.AuditLogService;
import com.worldcup.dataplatform.common.error.BusinessException;
import com.worldcup.dataplatform.common.error.ErrorCode;
import com.worldcup.dataplatform.common.pagination.PageResult;
import com.worldcup.dataplatform.fact.dto.FactCreateRequest;
import com.worldcup.dataplatform.fact.dto.FactMutationContext;
import com.worldcup.dataplatform.fact.dto.FactResponse;
import com.worldcup.dataplatform.fact.service.FactService;
import com.worldcup.dataplatform.review.dto.ReviewTaskCreateRequest;
import com.worldcup.dataplatform.review.dto.ReviewTaskDecisionRequest;
import com.worldcup.dataplatform.review.dto.ReviewTaskMutationContext;
import com.worldcup.dataplatform.review.dto.ReviewTaskQuery;
import com.worldcup.dataplatform.review.dto.ReviewTaskResponse;
import com.worldcup.dataplatform.review.service.ReviewTaskService;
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
class ReviewTaskServiceTests {

    @Autowired
    private ReviewTaskService reviewTaskService;

    @Autowired
    private FactService factService;

    @Autowired
    private AuditLogService auditLogService;

    private final ReviewTaskMutationContext context = new ReviewTaskMutationContext(
            "reviewer",
            "req-1",
            "trace-1",
            "127.0.0.1",
            "JUnit"
    );

    @Test
    void createsReviewTaskAndWritesAuditLog() {
        FactResponse fact = createFact("100");

        ReviewTaskResponse created = reviewTaskService.create(
                new ReviewTaskCreateRequest(fact.id(), "reviewer"),
                context
        );

        ReviewTaskResponse found = reviewTaskService.findById(created.id());

        assertThat(found.factId()).isEqualTo(fact.id());
        assertThat(found.assignedTo()).isEqualTo("reviewer");
        assertThat(found.status()).isEqualTo("PENDING");
        assertThat(found.decision()).isNull();
        assertThat(found.resolvedAt()).isNull();
        assertThat(auditLogService.findPage(new AuditLogQuery(
                "reviewer",
                "review:create",
                "review_task",
                String.valueOf(created.id()),
                1,
                10
        )).total()).isEqualTo(1);
    }

    @Test
    void listsReviewTasksByStatusAndAssignee() {
        FactResponse fact = createFact("100");
        reviewTaskService.create(new ReviewTaskCreateRequest(fact.id(), "reviewer"), context);

        PageResult<ReviewTaskResponse> page = reviewTaskService.findPage(new ReviewTaskQuery(
                fact.id(),
                "reviewer",
                "PENDING",
                null,
                1,
                10
        ));

        assertThat(page.total()).isEqualTo(1);
        assertThat(page.list()).extracting(ReviewTaskResponse::status).containsExactly("PENDING");
    }

    @Test
    void approvesTaskAndUpdatesFactReviewState() {
        FactResponse fact = createFact("100");
        ReviewTaskResponse task = reviewTaskService.create(new ReviewTaskCreateRequest(fact.id(), "reviewer"), context);

        ReviewTaskResponse approved = reviewTaskService.approve(
                task.id(),
                new ReviewTaskDecisionRequest("Evidence verified"),
                context
        );

        assertThat(approved.status()).isEqualTo("APPROVED");
        assertThat(approved.decision()).isEqualTo("APPROVE");
        assertThat(approved.resolvedAt()).isNotNull();
        assertThat(factService.findById(fact.id()).reviewState()).isEqualTo("APPROVED");
        assertThat(auditLogService.findPage(new AuditLogQuery(
                "reviewer",
                "review:approve",
                "review_task",
                String.valueOf(task.id()),
                1,
                10
        )).total()).isEqualTo(1);
    }

    @Test
    void rejectsTaskAndUpdatesFactReviewState() {
        FactResponse fact = createFact("100");
        ReviewTaskResponse task = reviewTaskService.create(new ReviewTaskCreateRequest(fact.id(), "reviewer"), context);

        ReviewTaskResponse rejected = reviewTaskService.reject(
                task.id(),
                new ReviewTaskDecisionRequest("Conflicting sources"),
                context
        );

        assertThat(rejected.status()).isEqualTo("REJECTED");
        assertThat(rejected.decision()).isEqualTo("REJECT");
        assertThat(factService.findById(fact.id()).reviewState()).isEqualTo("REJECTED");
    }

    @Test
    void requestEvidenceKeepsFactPending() {
        FactResponse fact = createFact("100");
        ReviewTaskResponse task = reviewTaskService.create(new ReviewTaskCreateRequest(fact.id(), "reviewer"), context);

        ReviewTaskResponse requested = reviewTaskService.requestEvidence(
                task.id(),
                new ReviewTaskDecisionRequest("Official source required"),
                context
        );

        assertThat(requested.status()).isEqualTo("NEEDS_EVIDENCE");
        assertThat(requested.decision()).isEqualTo("REQUEST_EVIDENCE");
        assertThat(factService.findById(fact.id()).reviewState()).isEqualTo("PENDING");
    }

    @Test
    void cannotResolveAlreadyResolvedTask() {
        FactResponse fact = createFact("100");
        ReviewTaskResponse task = reviewTaskService.create(new ReviewTaskCreateRequest(fact.id(), "reviewer"), context);
        reviewTaskService.approve(task.id(), new ReviewTaskDecisionRequest("Evidence verified"), context);

        assertThatThrownBy(() -> reviewTaskService.reject(
                task.id(),
                new ReviewTaskDecisionRequest("Too late"),
                context
        ))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.CONFLICT);
    }

    @Test
    void approvingTaskRequiresActor() {
        FactResponse fact = createFact("100");
        ReviewTaskResponse task = reviewTaskService.create(new ReviewTaskCreateRequest(fact.id(), "reviewer"), context);

        assertThatThrownBy(() -> reviewTaskService.approve(
                task.id(),
                new ReviewTaskDecisionRequest("Evidence verified"),
                new ReviewTaskMutationContext(null, "req-1", "trace-1", "127.0.0.1", "JUnit")
        ))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.BAD_REQUEST);
    }

    @Test
    void missingReviewTaskReturnsNotFound() {
        assertThatThrownBy(() -> reviewTaskService.findById(404L))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.NOT_FOUND);
    }

    private FactResponse createFact(String entityId) {
        FactMutationContext factContext = new FactMutationContext(
                context.actor(),
                context.requestId(),
                context.traceId(),
                context.ipAddress(),
                context.userAgent()
        );
        return factService.create(new FactCreateRequest(
                "PLAYER",
                entityId,
                "current_club",
                "OBJECT",
                Map.of("value", "Manchester City", "confidence", 0.92),
                null,
                "hash-current-club",
                new BigDecimal("0.92"),
                "Current club candidate"
        ), factContext);
    }
}
