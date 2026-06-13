package com.worldcup.dataplatform.review;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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
class ReviewTaskControllerTests {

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
                100L, "reviewer", "Reviewer", encoder.encode("correct-password"), true, now, now
        );
        jdbcTemplate.update(
                "INSERT INTO admin_user_roles (id, user_id, role_id, created_at) VALUES (?, ?, ?, ?)",
                201L, 100L, 1L, now
        );
        jdbcTemplate.update(
                "INSERT INTO role_permissions (id, role_id, permission_id, created_at) VALUES (?, ?, ?, ?)",
                301L, 1L, 16L, now
        );
    }

    @Test
    void reviewTaskEndpointsRequireBearerToken() throws Exception {
        mockMvc.perform(get("/api/admin/review-tasks"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHORIZED"));
    }

    @Test
    void createsListsReadsAndApprovesReviewTask() throws Exception {
        String token = loginAndExtractToken();
        long factId = createFact(token);

        long taskId = createReviewTask(token, factId);

        mockMvc.perform(get("/api/admin/review-tasks")
                        .header("Authorization", "Bearer " + token)
                        .param("factId", String.valueOf(factId))
                        .param("assignedTo", "reviewer")
                        .param("status", "PENDING")
                        .param("page", "1")
                        .param("pageSize", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.list[0].status").value("PENDING"));

        mockMvc.perform(get("/api/admin/review-tasks/{taskId}", taskId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.factId").value(factId))
                .andExpect(jsonPath("$.data.assignedTo").value("reviewer"));

        mockMvc.perform(post("/api/admin/review-tasks/{taskId}/approve", taskId)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "decisionNote", "Evidence verified"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("APPROVED"))
                .andExpect(jsonPath("$.data.decision").value("APPROVE"));

        mockMvc.perform(get("/api/admin/facts/{factId}", factId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.reviewState").value("APPROVED"));
    }

    @Test
    void rejectsAndRequestsEvidenceReviewTasks() throws Exception {
        String token = loginAndExtractToken();
        long rejectedFactId = createFact(token);
        long rejectedTaskId = createReviewTask(token, rejectedFactId);
        long needsEvidenceFactId = createFact(token);
        long needsEvidenceTaskId = createReviewTask(token, needsEvidenceFactId);

        mockMvc.perform(post("/api/admin/review-tasks/{taskId}/reject", rejectedTaskId)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "decisionNote", "Conflicting sources"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("REJECTED"))
                .andExpect(jsonPath("$.data.decision").value("REJECT"));

        mockMvc.perform(post("/api/admin/review-tasks/{taskId}/request-evidence", needsEvidenceTaskId)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "decisionNote", "Official source required"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("NEEDS_EVIDENCE"))
                .andExpect(jsonPath("$.data.decision").value("REQUEST_EVIDENCE"));
    }

    private long createReviewTask(String token, long factId) throws Exception {
        String body = mockMvc.perform(post("/api/admin/review-tasks")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "factId", factId,
                                "assignedTo", "reviewer"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("PENDING"))
                .andReturn()
                .getResponse()
                .getContentAsString();
        JsonNode root = objectMapper.readTree(body);
        return root.path("data").path("id").asLong();
    }

    private long createFact(String token) throws Exception {
        String body = mockMvc.perform(post("/api/admin/facts")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "entityType", "PLAYER",
                                "entityId", "100",
                                "factKey", "current_club",
                                "valueType", "OBJECT",
                                "valueJson", Map.of("value", "Manchester City", "confidence", 0.92),
                                "sourceHash", "hash-current-club",
                                "confidence", 0.92,
                                "summary", "Current club candidate"
                        ))))
                .andReturn()
                .getResponse()
                .getContentAsString();
        JsonNode root = objectMapper.readTree(body);
        return root.path("data").path("id").asLong();
    }

    private String loginAndExtractToken() throws Exception {
        String body = mockMvc.perform(post("/api/admin/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "username", "reviewer",
                                "password", "correct-password"
                        ))))
                .andReturn()
                .getResponse()
                .getContentAsString();
        JsonNode root = objectMapper.readTree(body);
        return root.path("data").path("accessToken").asText();
    }
}
