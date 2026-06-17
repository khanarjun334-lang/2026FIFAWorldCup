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
import com.worldcup.dataplatform.fact.dto.FactCreateRequest;
import com.worldcup.dataplatform.fact.dto.FactMutationContext;
import com.worldcup.dataplatform.fact.dto.FactResponse;
import com.worldcup.dataplatform.fact.dto.FactStateUpdateRequest;
import com.worldcup.dataplatform.fact.service.FactService;
import com.worldcup.dataplatform.publicapi.dto.PublicPlayerResponse;
import com.worldcup.dataplatform.publicapi.service.PublicPlayerService;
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
class PublicPlayerServiceTests {

    @Autowired
    private PublicPlayerService publicPlayerService;

    @Autowired
    private PublicationService publicationService;

    @Autowired
    private FactService factService;

    @Autowired
    private ApprovalService approvalService;

    private final PublicationMutationContext publicationContext = new PublicationMutationContext(
            "publisher",
            "req-public-player-1",
            "trace-public-player-1",
            "127.0.0.1",
            "JUnit"
    );

    @Test
    void findsPlayerDetailFromCurrentPublishedFacts() {
        publishFact("100", "name", Map.of("value", "Lionel Messi"), "PUB-PLAYER-NAME-001");
        publishFact("100", "country", Map.of("value", "Argentina"), "PUB-PLAYER-COUNTRY-001");
        publishFact("100", "position", Map.of("value", "Forward"), "PUB-PLAYER-POSITION-001");
        publishFact("100", "current_club", Map.of("value", "Inter Miami"), "PUB-PLAYER-CLUB-001");
        publishFact("100", "market_value", Map.of("amount", 45000000, "currency", "EUR"), "PUB-PLAYER-MV-001");
        publishFact("100", "injury_status", Map.of("value", "HEALTHY"), "PUB-PLAYER-INJURY-001");

        PublicPlayerResponse player = publicPlayerService.findById(100L);

        assertThat(player.id()).isEqualTo(100L);
        assertThat(player.name()).isEqualTo("Lionel Messi");
        assertThat(player.country()).isEqualTo("Argentina");
        assertThat(player.position()).isEqualTo("Forward");
        assertThat(player.currentClub()).isEqualTo("Inter Miami");
        assertThat(player.marketValue()).isEqualByComparingTo(new BigDecimal("45000000"));
        assertThat(player.marketValueCurrency()).isEqualTo("EUR");
        assertThat(player.injuryStatus()).isEqualTo("HEALTHY");
    }

    @Test
    void findsPlayerProfileMetricsAndEvidenceSummaryFromCurrentPublishedFacts() {
        publishFact("100", "name", Map.of("value", "Lionel Messi"), "PUB-PLAYER-NAME-001");
        publishFact("100", "profile", Map.of(
                "avatarUrl", "https://cdn.example.test/messi.png",
                "birthDate", "1987-06-24",
                "heightCm", 170,
                "preferredFoot", "LEFT",
                "jerseyNumber", 10
        ), "PUB-PLAYER-PROFILE-001");
        publishFact("100", "role_tags", Map.of(
                "tags", List.of("Captain", "Penalty taker", "Creator")
        ), "PUB-PLAYER-ROLES-001");
        publishFact("100", "capability_metrics", Map.of(
                "metrics", List.of(
                        Map.of("code", "creativity", "label", "Creativity", "value", 96, "unit", "score"),
                        Map.of("code", "pressing", "label", "Pressing", "value", 72, "unit", "score")
                )
        ), "PUB-PLAYER-METRICS-001");
        publishFact("100", "evidence_summary", Map.of(
                "totalCount", 6,
                "coveredCategories", List.of("identity", "career", "attributes"),
                "conflictCount", 1,
                "averageReliability", "0.92",
                "latestCapturedAt", "2026-06-16T08:00:00"
        ), "PUB-PLAYER-EVIDENCE-001");

        PublicPlayerResponse player = publicPlayerService.findById(100L);

        assertThat(player.profile().empty()).isFalse();
        assertThat(player.profile().avatarUrl()).isEqualTo("https://cdn.example.test/messi.png");
        assertThat(player.profile().birthDate()).isEqualTo("1987-06-24");
        assertThat(player.profile().heightCm()).isEqualTo(170);
        assertThat(player.profile().preferredFoot()).isEqualTo("LEFT");
        assertThat(player.profile().jerseyNumber()).isEqualTo(10);
        assertThat(player.roleTags()).containsExactly("Captain", "Penalty taker", "Creator");
        assertThat(player.capabilityMetrics()).hasSize(2);
        assertThat(player.capabilityMetrics().getFirst().code()).isEqualTo("creativity");
        assertThat(player.capabilityMetrics().getFirst().label()).isEqualTo("Creativity");
        assertThat(player.capabilityMetrics().getFirst().value()).isEqualByComparingTo(new BigDecimal("96"));
        assertThat(player.capabilityMetrics().getFirst().unit()).isEqualTo("score");
        assertThat(player.evidenceSummary().empty()).isFalse();
        assertThat(player.evidenceSummary().totalCount()).isEqualTo(6);
        assertThat(player.evidenceSummary().coveredCategories())
                .containsExactly("identity", "career", "attributes");
        assertThat(player.evidenceSummary().conflictCount()).isEqualTo(1);
        assertThat(player.evidenceSummary().averageReliability()).isEqualByComparingTo(new BigDecimal("0.92"));
        assertThat(player.evidenceSummary().latestCapturedAt()).isEqualTo("2026-06-16T08:00:00");
    }

    @Test
    void missingOptionalPlayerProfileAndEvidenceSummaryReturnExplicitEmptyStates() {
        publishFact("101", "name", Map.of("value", "No Evidence Player"), "PUB-PLAYER-NAME-002");

        PublicPlayerResponse player = publicPlayerService.findById(101L);

        assertThat(player.profile().empty()).isTrue();
        assertThat(player.roleTags()).isEmpty();
        assertThat(player.capabilityMetrics()).isEmpty();
        assertThat(player.evidenceSummary().empty()).isTrue();
        assertThat(player.evidenceSummary().totalCount()).isZero();
        assertThat(player.evidenceSummary().coveredCategories()).isEmpty();
        assertThat(player.evidenceSummary().conflictCount()).isZero();
        assertThat(player.evidenceSummary().averageReliability()).isNull();
        assertThat(player.evidenceSummary().latestCapturedAt()).isNull();
    }

    @Test
    void missingPlayerDetailReturnsNotFound() {
        assertThatThrownBy(() -> publicPlayerService.findById(404L))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.NOT_FOUND);
    }

    private void publishFact(
            String entityId,
            String factKey,
            Map<String, Object> valueJson,
            String publicationBatchId
    ) {
        FactResponse fact = factService.create(new FactCreateRequest(
                "PLAYER",
                entityId,
                factKey,
                "OBJECT",
                valueJson,
                null,
                "hash-public-player-" + entityId + "-" + factKey + "-" + publicationBatchId,
                new BigDecimal("0.95"),
                "Public player detail " + factKey
        ), factContext());
        FactResponse approved = factService.updateState(
                fact.id(),
                new FactStateUpdateRequest("APPROVED", null, "Verified by official source"),
                factContext()
        );
        ApprovalResponse approval = createApprovedApproval("PUBLICATION", "fact", String.valueOf(approved.id()));
        publicationService.publish(
                approved.id(),
                new PublicationPublishRequest(publicationBatchId, approval.id(), "Publish player detail fact"),
                publicationContext
        );
    }

    private ApprovalResponse createApprovedApproval(String approvalType, String targetType, String targetId) {
        ApprovalResponse approval = approvalService.create(
                new ApprovalCreateRequest(approvalType, targetType, targetId, "Approved public player operation"),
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
}
