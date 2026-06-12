package com.worldcup.dataplatform.fact;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.worldcup.dataplatform.audit.dto.AuditLogQuery;
import com.worldcup.dataplatform.audit.service.AuditLogService;
import com.worldcup.dataplatform.common.error.BusinessException;
import com.worldcup.dataplatform.common.error.ErrorCode;
import com.worldcup.dataplatform.common.pagination.PageResult;
import com.worldcup.dataplatform.fact.dto.FactCreateRequest;
import com.worldcup.dataplatform.fact.dto.FactMutationContext;
import com.worldcup.dataplatform.fact.dto.FactQuery;
import com.worldcup.dataplatform.fact.dto.FactResponse;
import com.worldcup.dataplatform.fact.dto.FactStateUpdateRequest;
import com.worldcup.dataplatform.fact.service.FactService;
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
class FactServiceTests {

    @Autowired
    private FactService factService;

    @Autowired
    private AuditLogService auditLogService;

    private final FactMutationContext context = new FactMutationContext(
            "admin",
            "req-1",
            "trace-1",
            "127.0.0.1",
            "JUnit"
    );

    @Test
    void createsFactWithDefaultStatesAndWritesAuditLog() {
        FactResponse created = factService.create(defaultCreateRequest("100"), context);

        FactResponse found = factService.findById(created.id());

        assertThat(found.entityType()).isEqualTo("PLAYER");
        assertThat(found.entityId()).isEqualTo("100");
        assertThat(found.factKey()).isEqualTo("current_club");
        assertThat(found.valueType()).isEqualTo("OBJECT");
        assertThat(found.valueJson().toString()).contains("Manchester City");
        assertThat(found.reviewState()).isEqualTo("PENDING");
        assertThat(found.publishState()).isEqualTo("DRAFT");
        assertThat(found.currentVersion()).isEqualTo(1);
        assertThat(found.confidence()).isEqualByComparingTo("0.92");
        assertThat(auditLogService.findPage(new AuditLogQuery(
                "admin",
                "fact:create",
                "fact",
                String.valueOf(created.id()),
                1,
                10
        )).total()).isEqualTo(1);
    }

    @Test
    void updatesFactStateAndWritesAuditLog() {
        FactResponse created = factService.create(defaultCreateRequest("100"), context);

        FactResponse updated = factService.updateState(
                created.id(),
                new FactStateUpdateRequest("APPROVED", "PUBLISHED", "Verified by official data feed"),
                context
        );

        assertThat(updated.reviewState()).isEqualTo("APPROVED");
        assertThat(updated.publishState()).isEqualTo("PUBLISHED");
        assertThat(updated.summary()).isEqualTo("Verified by official data feed");
        assertThat(updated.currentVersion()).isEqualTo(1);
        assertThat(auditLogService.findPage(new AuditLogQuery(
                "admin",
                "fact:state:update",
                "fact",
                String.valueOf(created.id()),
                1,
                10
        )).total()).isEqualTo(1);
    }

    @Test
    void rejectsUnknownReviewState() {
        FactResponse created = factService.create(defaultCreateRequest("100"), context);

        assertThatThrownBy(() -> factService.updateState(
                created.id(),
                new FactStateUpdateRequest("NEEDS_EVIDENCE", null, null),
                context
        ))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.BAD_REQUEST);
    }

    @Test
    void listsFactsByEntityStateAndKeyword() {
        factService.create(defaultCreateRequest("100"), context);
        factService.create(new FactCreateRequest(
                "PLAYER",
                "101",
                "market_value",
                "OBJECT",
                Map.of("value", 45000000, "unit", "EUR", "confidence", 0.88),
                null,
                "hash-market-value",
                new BigDecimal("0.88"),
                "Market value candidate"
        ), context);

        PageResult<FactResponse> page = factService.findPage(new FactQuery(
                "PLAYER",
                "100",
                "current_club",
                "PENDING",
                "DRAFT",
                "club",
                1,
                10
        ));

        assertThat(page.total()).isEqualTo(1);
        assertThat(page.list()).extracting(FactResponse::entityId).containsExactly("100");
    }

    @Test
    void missingFactReturnsNotFound() {
        assertThatThrownBy(() -> factService.findById(404L))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.NOT_FOUND);
    }

    private FactCreateRequest defaultCreateRequest(String entityId) {
        return new FactCreateRequest(
                "PLAYER",
                entityId,
                "current_club",
                "OBJECT",
                Map.of("value", "Manchester City", "confidence", 0.92),
                null,
                "hash-current-club",
                new BigDecimal("0.92"),
                "Current club candidate"
        );
    }
}
