package com.worldcup.dataplatform.publicapi;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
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
                .andExpect(jsonPath("$.data.sourceFactId").doesNotExist());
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
