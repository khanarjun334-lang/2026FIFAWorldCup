package com.worldcup.dataplatform.evidence;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.worldcup.dataplatform.audit.dto.AuditLogQuery;
import com.worldcup.dataplatform.audit.service.AuditLogService;
import com.worldcup.dataplatform.common.error.BusinessException;
import com.worldcup.dataplatform.common.error.ErrorCode;
import com.worldcup.dataplatform.common.pagination.PageResult;
import com.worldcup.dataplatform.evidence.dto.EvidenceCreateRequest;
import com.worldcup.dataplatform.evidence.dto.EvidenceMutationContext;
import com.worldcup.dataplatform.evidence.dto.EvidenceQuery;
import com.worldcup.dataplatform.evidence.dto.EvidenceResponse;
import com.worldcup.dataplatform.evidence.service.EvidenceService;
import com.worldcup.dataplatform.fact.dto.FactCreateRequest;
import com.worldcup.dataplatform.fact.dto.FactMutationContext;
import com.worldcup.dataplatform.fact.dto.FactResponse;
import com.worldcup.dataplatform.fact.service.FactService;
import com.worldcup.dataplatform.source.dto.SourceCreateRequest;
import com.worldcup.dataplatform.source.dto.SourceMutationContext;
import com.worldcup.dataplatform.source.dto.SourceResponse;
import com.worldcup.dataplatform.source.service.SourceService;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;

@SpringBootTest
@ActiveProfiles("test")
@Sql("/sql/foundation-test-schema.sql")
class EvidenceServiceTests {

    @Autowired
    private EvidenceService evidenceService;

    @Autowired
    private FactService factService;

    @Autowired
    private SourceService sourceService;

    @Autowired
    private AuditLogService auditLogService;

    private final EvidenceMutationContext context = new EvidenceMutationContext(
            "admin",
            "req-1",
            "trace-1",
            "127.0.0.1",
            "JUnit"
    );

    @Test
    void addsEvidenceToFactAndWritesAuditLog() {
        FactResponse fact = createFact("100");
        SourceResponse source = createSource();

        EvidenceResponse created = evidenceService.addToFact(fact.id(), createRequest(source.id()), context);

        EvidenceResponse found = evidenceService.findById(created.id());

        assertThat(found.factId()).isEqualTo(fact.id());
        assertThat(found.sourceId()).isEqualTo(source.id());
        assertThat(found.url()).isEqualTo("https://www.fifa.com/current-club");
        assertThat(found.sourceTitle()).isEqualTo("Official squad update");
        assertThat(found.reliabilityScore()).isEqualByComparingTo("0.95");
        assertThat(found.conflict()).isFalse();
        assertThat(found.rawPayload().toString()).contains("currentClub");
        assertThat(auditLogService.findPage(new AuditLogQuery(
                "admin",
                "evidence:create",
                "evidence",
                String.valueOf(created.id()),
                1,
                10
        )).total()).isEqualTo(1);
    }

    @Test
    void rejectsUnknownFact() {
        SourceResponse source = createSource();

        assertThatThrownBy(() -> evidenceService.addToFact(404L, createRequest(source.id()), context))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.NOT_FOUND);
    }

    @Test
    void rejectsUnknownSource() {
        FactResponse fact = createFact("100");

        assertThatThrownBy(() -> evidenceService.addToFact(fact.id(), createRequest(404L), context))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.NOT_FOUND);
    }

    @Test
    void listsEvidenceByFactAndKeyword() {
        FactResponse fact = createFact("100");
        SourceResponse source = createSource();
        evidenceService.addToFact(fact.id(), createRequest(source.id()), context);

        PageResult<EvidenceResponse> page = evidenceService.findPage(new EvidenceQuery(
                fact.id(),
                source.id(),
                false,
                "squad",
                1,
                10
        ));

        assertThat(page.total()).isEqualTo(1);
        assertThat(page.list()).extracting(EvidenceResponse::sourceTitle).containsExactly("Official squad update");
    }

    @Test
    void marksEvidenceConflictAndWritesAuditLog() {
        FactResponse fact = createFact("100");
        SourceResponse source = createSource();
        EvidenceResponse created = evidenceService.addToFact(fact.id(), createRequest(source.id()), context);

        EvidenceResponse conflict = evidenceService.setConflict(created.id(), true, context);

        assertThat(conflict.conflict()).isTrue();
        assertThat(auditLogService.findPage(new AuditLogQuery(
                "admin",
                "evidence:conflict:update",
                "evidence",
                String.valueOf(created.id()),
                1,
                10
        )).total()).isEqualTo(1);
    }

    @Test
    void missingEvidenceReturnsNotFound() {
        assertThatThrownBy(() -> evidenceService.findById(404L))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.NOT_FOUND);
    }

    private EvidenceCreateRequest createRequest(Long sourceId) {
        return new EvidenceCreateRequest(
                sourceId,
                "https://www.fifa.com/current-club",
                "Official squad update",
                "The player is listed with Manchester City.",
                "https://snapshot.example.com/current-club",
                LocalDateTime.of(2026, 6, 13, 4, 0),
                new BigDecimal("0.95"),
                false,
                Map.of("currentClub", "Manchester City", "source", "FIFA")
        );
    }

    private SourceResponse createSource() {
        SourceMutationContext sourceContext = new SourceMutationContext(
                context.actor(),
                context.requestId(),
                context.traceId(),
                context.ipAddress(),
                context.userAgent()
        );
        return sourceService.create(new SourceCreateRequest(
                "FIFA",
                "OFFICIAL",
                "https://www.fifa.com",
                5,
                true,
                "Official source"
        ), sourceContext);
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
