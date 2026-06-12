package com.worldcup.dataplatform.approval;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.worldcup.dataplatform.approval.dto.ApprovalCreateRequest;
import com.worldcup.dataplatform.approval.dto.ApprovalDecisionRequest;
import com.worldcup.dataplatform.approval.dto.ApprovalMutationContext;
import com.worldcup.dataplatform.approval.dto.ApprovalQuery;
import com.worldcup.dataplatform.approval.dto.ApprovalResponse;
import com.worldcup.dataplatform.approval.service.ApprovalService;
import com.worldcup.dataplatform.audit.dto.AuditLogQuery;
import com.worldcup.dataplatform.audit.service.AuditLogService;
import com.worldcup.dataplatform.common.error.BusinessException;
import com.worldcup.dataplatform.common.error.ErrorCode;
import com.worldcup.dataplatform.common.pagination.PageResult;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;

@SpringBootTest
@ActiveProfiles("test")
@Sql("/sql/foundation-test-schema.sql")
class ApprovalServiceTests {

    @Autowired
    private ApprovalService approvalService;

    @Autowired
    private AuditLogService auditLogService;

    private final ApprovalMutationContext context = new ApprovalMutationContext(
            "admin",
            "req-approval-1",
            "trace-approval-1",
            "127.0.0.1",
            "JUnit"
    );

    @Test
    void createsApprovalAndWritesAuditLog() {
        ApprovalResponse created = approvalService.create(
                new ApprovalCreateRequest("PUBLICATION", "fact", "100", "Publish verified fact"),
                context
        );

        ApprovalResponse found = approvalService.findById(created.id());

        assertThat(created.status()).isEqualTo("PENDING");
        assertThat(found.approvalType()).isEqualTo("PUBLICATION");
        assertThat(found.targetType()).isEqualTo("fact");
        assertThat(found.targetId()).isEqualTo("100");
        assertThat(found.requestedBy()).isEqualTo("admin");
        assertThat(auditLogService.findPage(new AuditLogQuery(
                "admin",
                "approval:create",
                "approval",
                String.valueOf(created.id()),
                1,
                10
        )).total()).isEqualTo(1);
    }

    @Test
    void approvesAndRejectsPendingApprovals() {
        ApprovalResponse approval = approvalService.create(
                new ApprovalCreateRequest("PUBLICATION", "fact", "100", "Publish verified fact"),
                context
        );
        ApprovalResponse rejectionSource = approvalService.create(
                new ApprovalCreateRequest("ROLLBACK", "publication", "PUB-20260613-001", "Rollback broken batch"),
                context
        );

        ApprovalResponse approved = approvalService.approve(
                approval.id(),
                new ApprovalDecisionRequest("Evidence verified"),
                context
        );
        ApprovalResponse rejected = approvalService.reject(
                rejectionSource.id(),
                new ApprovalDecisionRequest("Snapshot is incomplete"),
                context
        );

        assertThat(approved.status()).isEqualTo("APPROVED");
        assertThat(approved.approvedBy()).isEqualTo("admin");
        assertThat(approved.resolvedAt()).isNotNull();
        assertThat(rejected.status()).isEqualTo("REJECTED");
        assertThat(rejected.reason()).isEqualTo("Snapshot is incomplete");
        assertThat(auditLogService.findPage(new AuditLogQuery(
                "admin",
                "approval:approve",
                "approval",
                String.valueOf(approval.id()),
                1,
                10
        )).total()).isEqualTo(1);
    }

    @Test
    void resolvedApprovalCannotBeApprovedAgain() {
        ApprovalResponse approval = approvalService.create(
                new ApprovalCreateRequest("PUBLICATION", "fact", "100", "Publish verified fact"),
                context
        );
        approvalService.approve(approval.id(), new ApprovalDecisionRequest("Evidence verified"), context);

        assertThatThrownBy(() -> approvalService.approve(
                approval.id(),
                new ApprovalDecisionRequest("Second approval"),
                context
        ))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.CONFLICT);
    }

    @Test
    void listsApprovalsByStatusAndTarget() {
        approvalService.create(new ApprovalCreateRequest("PUBLICATION", "fact", "100", "Publish fact 100"), context);
        ApprovalResponse second = approvalService.create(
                new ApprovalCreateRequest("ROLLBACK", "publication", "PUB-20260613-001", "Rollback batch"),
                context
        );
        approvalService.reject(second.id(), new ApprovalDecisionRequest("Missing snapshot"), context);

        PageResult<ApprovalResponse> page = approvalService.findPage(new ApprovalQuery(
                null,
                "fact",
                "100",
                "PENDING",
                null,
                null,
                1,
                10
        ));

        assertThat(page.total()).isEqualTo(1);
        assertThat(page.list()).extracting(ApprovalResponse::targetId).containsExactly("100");
    }

    @Test
    void missingApprovalReturnsNotFound() {
        assertThatThrownBy(() -> approvalService.findById(404L))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.NOT_FOUND);
    }
}
