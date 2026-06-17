package com.worldcup.dataplatform.publicapi;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.worldcup.dataplatform.approval.dto.ApprovalCreateRequest;
import com.worldcup.dataplatform.approval.dto.ApprovalDecisionRequest;
import com.worldcup.dataplatform.approval.dto.ApprovalMutationContext;
import com.worldcup.dataplatform.approval.dto.ApprovalResponse;
import com.worldcup.dataplatform.approval.service.ApprovalService;
import com.worldcup.dataplatform.fact.dto.FactCreateRequest;
import com.worldcup.dataplatform.fact.dto.FactMutationContext;
import com.worldcup.dataplatform.fact.dto.FactResponse;
import com.worldcup.dataplatform.fact.dto.FactStateUpdateRequest;
import com.worldcup.dataplatform.fact.service.FactService;
import com.worldcup.dataplatform.publication.dto.PublicationMutationContext;
import com.worldcup.dataplatform.publication.dto.PublicationPublishRequest;
import com.worldcup.dataplatform.publication.service.PublicationService;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Sql("/sql/foundation-test-schema.sql")
class PublicPlayerControllerTests {

    @Autowired
    private MockMvc mockMvc;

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
    void publicPlayerDetailDoesNotRequireBearerToken() throws Exception {
        publishFact("100", "name", Map.of("value", "Lionel Messi"), "PUB-PLAYER-NAME-001");
        publishFact("100", "country", Map.of("value", "Argentina"), "PUB-PLAYER-COUNTRY-001");
        publishFact("100", "position", Map.of("value", "Forward"), "PUB-PLAYER-POSITION-001");
        publishFact("100", "current_club", Map.of("value", "Inter Miami"), "PUB-PLAYER-CLUB-001");
        publishFact("100", "market_value", Map.of("amount", 45000000, "currency", "EUR"), "PUB-PLAYER-MV-001");
        publishFact("100", "injury_status", Map.of("value", "HEALTHY"), "PUB-PLAYER-INJURY-001");
        publishFact("100", "profile", Map.of(
                "avatarUrl", "https://cdn.example.test/messi.png",
                "birthDate", "1987-06-24",
                "heightCm", 170,
                "preferredFoot", "LEFT",
                "jerseyNumber", 10
        ), "PUB-PLAYER-PROFILE-001");
        publishFact("100", "role_tags", Map.of(
                "tags", List.of("Captain", "Penalty taker")
        ), "PUB-PLAYER-ROLES-001");
        publishFact("100", "capability_metrics", Map.of(
                "metrics", List.of(
                        Map.of("code", "creativity", "label", "Creativity", "value", 96, "unit", "score")
                )
        ), "PUB-PLAYER-METRICS-001");
        publishFact("100", "evidence_summary", Map.of(
                "totalCount", 6,
                "coveredCategories", List.of("identity", "career", "attributes"),
                "conflictCount", 1,
                "averageReliability", "0.92",
                "latestCapturedAt", "2026-06-16T08:00:00"
        ), "PUB-PLAYER-EVIDENCE-001");

        mockMvc.perform(get("/api/public/players/{playerId}", 100))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(100))
                .andExpect(jsonPath("$.data.name").value("Lionel Messi"))
                .andExpect(jsonPath("$.data.country").value("Argentina"))
                .andExpect(jsonPath("$.data.position").value("Forward"))
                .andExpect(jsonPath("$.data.currentClub").value("Inter Miami"))
                .andExpect(jsonPath("$.data.marketValue").value(45000000))
                .andExpect(jsonPath("$.data.marketValueCurrency").value("EUR"))
                .andExpect(jsonPath("$.data.injuryStatus").value("HEALTHY"))
                .andExpect(jsonPath("$.data.profile.empty").value(false))
                .andExpect(jsonPath("$.data.profile.avatarUrl").value("https://cdn.example.test/messi.png"))
                .andExpect(jsonPath("$.data.profile.birthDate").value("1987-06-24"))
                .andExpect(jsonPath("$.data.profile.heightCm").value(170))
                .andExpect(jsonPath("$.data.profile.preferredFoot").value("LEFT"))
                .andExpect(jsonPath("$.data.profile.jerseyNumber").value(10))
                .andExpect(jsonPath("$.data.roleTags[0]").value("Captain"))
                .andExpect(jsonPath("$.data.roleTags[1]").value("Penalty taker"))
                .andExpect(jsonPath("$.data.capabilityMetrics[0].code").value("creativity"))
                .andExpect(jsonPath("$.data.capabilityMetrics[0].label").value("Creativity"))
                .andExpect(jsonPath("$.data.capabilityMetrics[0].value").value(96))
                .andExpect(jsonPath("$.data.capabilityMetrics[0].unit").value("score"))
                .andExpect(jsonPath("$.data.evidenceSummary.empty").value(false))
                .andExpect(jsonPath("$.data.evidenceSummary.totalCount").value(6))
                .andExpect(jsonPath("$.data.evidenceSummary.coveredCategories[0]").value("identity"))
                .andExpect(jsonPath("$.data.evidenceSummary.coveredCategories[1]").value("career"))
                .andExpect(jsonPath("$.data.evidenceSummary.coveredCategories[2]").value("attributes"))
                .andExpect(jsonPath("$.data.evidenceSummary.conflictCount").value(1))
                .andExpect(jsonPath("$.data.evidenceSummary.averageReliability").value(0.92))
                .andExpect(jsonPath("$.data.evidenceSummary.latestCapturedAt").value("2026-06-16T08:00:00"))
                .andExpect(jsonPath("$.data.sourceFactId").doesNotExist());
    }

    @Test
    void publicPlayerDetailReturnsStructuredEmptyStateWhenProfileOrEvidenceIsMissing() throws Exception {
        publishFact("101", "name", Map.of("value", "No Evidence Player"), "PUB-PLAYER-NAME-002");

        mockMvc.perform(get("/api/public/players/{playerId}", 101))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.profile.empty").value(true))
                .andExpect(jsonPath("$.data.roleTags").isEmpty())
                .andExpect(jsonPath("$.data.capabilityMetrics").isEmpty())
                .andExpect(jsonPath("$.data.evidenceSummary.empty").value(true))
                .andExpect(jsonPath("$.data.evidenceSummary.totalCount").value(0))
                .andExpect(jsonPath("$.data.evidenceSummary.coveredCategories").isEmpty())
                .andExpect(jsonPath("$.data.evidenceSummary.conflictCount").value(0))
                .andExpect(jsonPath("$.data.evidenceSummary.averageReliability").value(nullValue()))
                .andExpect(jsonPath("$.data.evidenceSummary.latestCapturedAt").value(nullValue()));
    }

    @Test
    void publicPlayerDetailReturnsNotFoundForUnpublishedPlayer() throws Exception {
        mockMvc.perform(get("/api/public/players/{playerId}", 404))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));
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
                "hash-public-player-controller-" + entityId + "-" + factKey + "-" + publicationBatchId,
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
