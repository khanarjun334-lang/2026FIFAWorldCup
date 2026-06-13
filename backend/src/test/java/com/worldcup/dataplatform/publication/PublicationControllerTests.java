package com.worldcup.dataplatform.publication;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.LocalDateTime;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Sql("/sql/foundation-test-schema.sql")
class PublicationControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void setUpUser() {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        LocalDateTime now = LocalDateTime.now();
        jdbcTemplate.update(
                """
                INSERT INTO admin_users (id, username, display_name, password_hash, enabled, created_at, updated_at)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """,
                100L, "publisher", "Publisher", encoder.encode("correct-password"), true, now, now
        );
        jdbcTemplate.update(
                "INSERT INTO admin_user_roles (id, user_id, role_id, created_at) VALUES (?, ?, ?, ?)",
                201L, 100L, 1L, now
        );
        jdbcTemplate.update(
                "INSERT INTO role_permissions (id, role_id, permission_id, created_at) VALUES (?, ?, ?, ?)",
                301L, 1L, 18L, now
        );
    }

    @Test
    void publicationEndpointsRequireBearerToken() throws Exception {
        mockMvc.perform(get("/api/admin/publications"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHORIZED"));
    }

    @Test
    void publishesAndListsApprovedFact() throws Exception {
        String token = loginAndExtractToken();
        long factId = createApprovedFact(token, "100");
        long approvalId = createAndApproveApproval(token, "PUBLICATION", "fact", String.valueOf(factId));

        mockMvc.perform(post("/api/admin/publications/{factId}/publish", factId)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "publicationBatchId", "PUB-20260613-001",
                                "approvalRecordId", approvalId,
                                "publishNote", "First public release"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.record.factId").value(factId))
                .andExpect(jsonPath("$.data.record.publishStatus").value("PUBLISHED"))
                .andExpect(jsonPath("$.data.snapshot.publicationBatchId").value("PUB-20260613-001"))
                .andExpect(jsonPath("$.data.snapshot.snapshotJson.entityType").value("PLAYER"))
                .andExpect(jsonPath("$.data.snapshot.isCurrent").value(true));

        mockMvc.perform(get("/api/admin/publications")
                        .header("Authorization", "Bearer " + token)
                        .param("factId", String.valueOf(factId))
                        .param("publishStatus", "PUBLISHED")
                        .param("publicationBatchId", "PUB-20260613-001")
                        .param("publishedBy", "publisher")
                        .param("page", "1")
                        .param("pageSize", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.list[0].publicationBatchId").value("PUB-20260613-001"));
    }

    @Test
    void rollsBackPublicationBatch() throws Exception {
        String token = loginAndExtractToken();
        long factId = createApprovedFact(token, "100");
        long firstApprovalId = createAndApproveApproval(token, "PUBLICATION", "fact", String.valueOf(factId));
        publish(token, factId, "PUB-20260613-001", firstApprovalId);
        long secondApprovalId = createAndApproveApproval(token, "PUBLICATION", "fact", String.valueOf(factId));
        publish(token, factId, "PUB-20260613-002", secondApprovalId);
        long rollbackApprovalId = createAndApproveApproval(token, "ROLLBACK", "publication", "PUB-20260613-001");

        mockMvc.perform(post("/api/admin/publications/{publicationBatchId}/rollback", "PUB-20260613-001")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "approvalRecordId", rollbackApprovalId,
                                "reason", "Restore previous snapshot"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.publicationBatchId").value("PUB-20260613-001"))
                .andExpect(jsonPath("$.data.affectedSnapshotCount").value(1));
    }

    private long createApprovedFact(String token, String entityId) throws Exception {
        long factId = createFact(token, entityId);
        mockMvc.perform(put("/api/admin/facts/{factId}/state", factId)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "reviewState", "APPROVED",
                                "summary", "Verified by official source"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.reviewState").value("APPROVED"));
        return factId;
    }

    private long createFact(String token, String entityId) throws Exception {
        String body = mockMvc.perform(post("/api/admin/facts")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "entityType", "PLAYER",
                                "entityId", entityId,
                                "factKey", "current_club",
                                "valueType", "OBJECT",
                                "valueJson", Map.of("value", "Manchester City", "confidence", 0.92),
                                "sourceHash", "hash-current-club-" + entityId,
                                "confidence", 0.92,
                                "summary", "Current club candidate"
                        ))))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
        JsonNode root = objectMapper.readTree(body);
        return root.path("data").path("id").asLong();
    }

    private long createAndApproveApproval(
            String token,
            String approvalType,
            String targetType,
            String targetId
    ) throws Exception {
        String body = mockMvc.perform(post("/api/admin/approvals")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "approvalType", approvalType,
                                "targetType", targetType,
                                "targetId", targetId,
                                "reason", "Approved publication operation"
                        ))))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
        JsonNode root = objectMapper.readTree(body);
        long approvalId = root.path("data").path("id").asLong();
        mockMvc.perform(post("/api/admin/approvals/{approvalId}/approve", approvalId)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "reason", "Approved"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("APPROVED"));
        return approvalId;
    }

    private void publish(String token, long factId, String publicationBatchId, long approvalId) throws Exception {
        mockMvc.perform(post("/api/admin/publications/{factId}/publish", factId)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "publicationBatchId", publicationBatchId,
                                "approvalRecordId", approvalId
                        ))))
                .andExpect(status().isOk());
    }

    private String loginAndExtractToken() throws Exception {
        String body = mockMvc.perform(post("/api/admin/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "username", "publisher",
                                "password", "correct-password"
                        ))))
                .andReturn()
                .getResponse()
                .getContentAsString();
        JsonNode root = objectMapper.readTree(body);
        return root.path("data").path("accessToken").asText();
    }
}
