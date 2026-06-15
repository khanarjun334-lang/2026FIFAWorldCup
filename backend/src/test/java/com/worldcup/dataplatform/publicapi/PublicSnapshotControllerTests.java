package com.worldcup.dataplatform.publicapi;

import static org.hamcrest.Matchers.containsInAnyOrder;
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
class PublicSnapshotControllerTests {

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
            "req-public-snapshot-1",
            "trace-public-snapshot-1",
            "127.0.0.1",
            "JUnit"
    );

    @Test
    void publicSnapshotDetailDoesNotRequireBearerToken() throws Exception {
        FactResponse name = createApprovedFact(
                "100",
                "name",
                Map.of("value", "Lionel Messi"),
                "hash-public-controller-detail-name-100-v1",
                "Official player name"
        );
        FactResponse currentClub = createApprovedFact(
                "100",
                "current_club",
                Map.of("value", "Inter Miami", "confidence", 0.95),
                "hash-public-controller-detail-club-100-v1",
                "Current club candidate"
        );
        publish(name, "PUB-20260613-NAME-001");
        publish(currentClub, "PUB-20260613-CLUB-001");

        mockMvc.perform(get("/api/public/snapshots/{entityType}/{entityId}", "PLAYER", "100"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.entityType").value("PLAYER"))
                .andExpect(jsonPath("$.data.entityId").value("100"))
                .andExpect(jsonPath("$.data.facts.name.factKey").value("name"))
                .andExpect(jsonPath("$.data.facts.name.valueJson.value").value("Lionel Messi"))
                .andExpect(jsonPath("$.data.facts.name.sourceFactId").doesNotExist())
                .andExpect(jsonPath("$.data.facts.current_club.factKey").value("current_club"))
                .andExpect(jsonPath("$.data.facts.current_club.valueJson.value").value("Inter Miami"))
                .andExpect(jsonPath("$.data.facts.current_club.sourceFactId").doesNotExist())
                .andExpect(jsonPath("$.data.snapshots.length()").value(2))
                .andExpect(jsonPath("$.data.snapshots[*].snapshotJson.sourceFactId").doesNotExist())
                .andExpect(jsonPath("$.data.snapshots[*].sourceFactId").doesNotExist());
    }

    @Test
    void publicSnapshotListReturnsOnlyCurrentSnapshots() throws Exception {
        FactResponse fact = createApprovedFact("100");
        publish(fact, "PUB-20260613-001");
        publish(fact, "PUB-20260613-002");

        mockMvc.perform(get("/api/public/snapshots")
                        .param("entityType", "PLAYER")
                        .param("page", "1")
                        .param("pageSize", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.list[0].publicationBatchId").value("PUB-20260613-002"));
    }

    @Test
    void publicSnapshotEntityFactsDoesNotRequireBearerToken() throws Exception {
        FactResponse name = createApprovedFact(
                "100",
                "name",
                Map.of("value", "Lionel Messi"),
                "hash-public-controller-name-100-v1",
                "Official player name"
        );
        FactResponse currentClub = createApprovedFact(
                "100",
                "current_club",
                Map.of("value", "Inter Miami", "confidence", 0.95),
                "hash-public-controller-club-100-v1",
                "Current club candidate"
        );
        publish(name, "PUB-20260613-NAME-001");
        publish(currentClub, "PUB-20260613-CLUB-001");

        mockMvc.perform(get("/api/public/snapshots/{entityType}/{entityId}/facts", "PLAYER", "100"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(2))
                .andExpect(jsonPath("$.data[*].snapshotJson.factKey")
                        .value(containsInAnyOrder("name", "current_club")))
                .andExpect(jsonPath("$.data[*].snapshotJson.sourceFactId").doesNotExist())
                .andExpect(jsonPath("$.data[*].sourceFactId").doesNotExist());
    }

    @Test
    void publicSnapshotDetailReturnsNotFoundForUnpublishedEntity() throws Exception {
        mockMvc.perform(get("/api/public/snapshots/{entityType}/{entityId}", "PLAYER", "404"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("NOT_FOUND"));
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
                "hash-public-controller-" + entityId + "-current-club",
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
}
