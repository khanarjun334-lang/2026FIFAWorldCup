package com.worldcup.dataplatform.adminoperations;

import static org.hamcrest.Matchers.containsInAnyOrder;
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
class AdminDataOperationsControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void setUpDataOperations() {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        LocalDateTime now = LocalDateTime.now();
        jdbcTemplate.update(
                """
                INSERT INTO admin_users (id, username, display_name, password_hash, enabled, created_at, updated_at)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """,
                100L, "admin", "Admin User", encoder.encode("correct-password"), true, now, now
        );
        jdbcTemplate.update(
                "INSERT INTO admin_user_roles (id, user_id, role_id, created_at) VALUES (?, ?, ?, ?)",
                201L, 100L, 1L, now
        );

        jdbcTemplate.update(
                """
                INSERT INTO admin_users (id, username, display_name, password_hash, enabled, created_at, updated_at)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """,
                101L, "source_user", "Source User", encoder.encode("correct-password"), true, now, now
        );
        jdbcTemplate.update(
                "INSERT INTO admin_user_roles (id, user_id, role_id, created_at) VALUES (?, ?, ?, ?)",
                202L, 101L, 2L, now
        );
        jdbcTemplate.update(
                "INSERT INTO role_permissions (id, role_id, permission_id, created_at) VALUES (?, ?, ?, ?)",
                301L, 2L, 3L, now
        );

        insertSource(1000L, "FIFA", "OFFICIAL", true, now.minusHours(3));
        insertSource(1001L, "Trusted Media", "MEDIA", true, now.minusHours(2));
        insertSource(1002L, "Archived API", "OFFICIAL", false, now.minusHours(1));

        insertSyncJob(2000L, "team-import", "batch-1", "sync-1", "FAILED", now.minusMinutes(40));
        insertSyncJob(2001L, "team-import", "batch-1", "sync-2", "DEAD_LETTER", now.minusMinutes(30));
        insertSyncJob(2002L, "player-import", "batch-2", "sync-3", "SUCCESS", now.minusMinutes(20));
        insertSyncJob(2003L, "match-import", "batch-3", "sync-4", "RUNNING", now.minusMinutes(10));

        insertReviewTask(3000L, "PENDING", now.minusMinutes(25));
        insertReviewTask(3001L, "NEEDS_EVIDENCE", now.minusMinutes(15));
        insertReviewTask(3002L, "APPROVED", now.minusMinutes(5));
    }

    @Test
    void superAdminCanReadDataOperationsOverview() throws Exception {
        String token = loginAndExtractToken("admin");

        mockMvc.perform(get("/api/admin/data-operations/overview")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.username").value("admin"))
                .andExpect(jsonPath("$.data.sources.available").value(true))
                .andExpect(jsonPath("$.data.sources.total").value(3))
                .andExpect(jsonPath("$.data.sources.enabledCount").value(2))
                .andExpect(jsonPath("$.data.sources.disabledCount").value(1))
                .andExpect(jsonPath("$.data.sources.typeCounts.OFFICIAL").value(2))
                .andExpect(jsonPath("$.data.sources.recent[0].id").value(1002))
                .andExpect(jsonPath("$.data.sync.available").value(true))
                .andExpect(jsonPath("$.data.sync.total").value(4))
                .andExpect(jsonPath("$.data.sync.statusCounts.RUNNING").value(1))
                .andExpect(jsonPath("$.data.sync.statusCounts.FAILED").value(1))
                .andExpect(jsonPath("$.data.sync.statusCounts.DEAD_LETTER").value(1))
                .andExpect(jsonPath("$.data.sync.recent[0].id").value(2003))
                .andExpect(jsonPath("$.data.review.available").value(true))
                .andExpect(jsonPath("$.data.review.total").value(3))
                .andExpect(jsonPath("$.data.review.statusCounts.PENDING").value(1))
                .andExpect(jsonPath("$.data.review.statusCounts.NEEDS_EVIDENCE").value(1))
                .andExpect(jsonPath("$.data.review.statusCounts.APPROVED").value(1));
    }

    @Test
    void dataOperationsOverviewDegradesUnauthorizedSections() throws Exception {
        String token = loginAndExtractToken("source_user");

        mockMvc.perform(get("/api/admin/data-operations/overview")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.username").value("source_user"))
                .andExpect(jsonPath("$.data.permissions[*]", containsInAnyOrder("source:read")))
                .andExpect(jsonPath("$.data.sources.available").value(true))
                .andExpect(jsonPath("$.data.sources.total").value(3))
                .andExpect(jsonPath("$.data.sync.available").value(false))
                .andExpect(jsonPath("$.data.sync.requiredPermission").value("sync:read"))
                .andExpect(jsonPath("$.data.sync.total").value(0))
                .andExpect(jsonPath("$.data.sync.recent").isArray())
                .andExpect(jsonPath("$.data.review.available").value(false))
                .andExpect(jsonPath("$.data.review.requiredPermission").value("review:read"))
                .andExpect(jsonPath("$.data.review.total").value(0));
    }

    private void insertSource(Long id, String name, String type, boolean enabled, LocalDateTime timestamp) {
        jdbcTemplate.update(
                """
                INSERT INTO evidence_sources (
                    id, name, type, base_url, authority_level, enabled, notes, created_at, updated_at
                ) VALUES (?, ?, ?, ?, 5, ?, NULL, ?, ?)
                """,
                id,
                name,
                type,
                "https://example.com/" + id,
                enabled,
                timestamp,
                timestamp
        );
    }

    private void insertSyncJob(
            Long id,
            String jobCode,
            String jobBatchId,
            String idempotencyKey,
            String status,
            LocalDateTime timestamp
    ) {
        jdbcTemplate.update(
                """
                INSERT INTO sync_jobs (
                    id, job_code, job_batch_id, idempotency_key, source_id, source_hash, status,
                    retry_count, max_retry_count, failure_type, retryable, dead_letter_reason,
                    replay_from_batch_id, raw_payload, created_at, updated_at
                ) VALUES (?, ?, ?, ?, NULL, NULL, ?, 0, 3, NULL, TRUE, NULL, NULL, '{}', ?, ?)
                """,
                id,
                jobCode,
                jobBatchId,
                idempotencyKey,
                status,
                timestamp,
                timestamp
        );
    }

    private void insertReviewTask(Long id, String status, LocalDateTime timestamp) {
        jdbcTemplate.update(
                """
                INSERT INTO review_tasks (
                    id, fact_id, assigned_to, status, decision, decision_note, created_at, updated_at, resolved_at
                ) VALUES (?, ?, 'admin', ?, NULL, NULL, ?, ?, NULL)
                """,
                id,
                id,
                status,
                timestamp,
                timestamp
        );
    }

    private String loginAndExtractToken(String username) throws Exception {
        String body = mockMvc.perform(post("/api/admin/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "username", username,
                                "password", "correct-password"
                        ))))
                .andReturn()
                .getResponse()
                .getContentAsString();
        JsonNode root = objectMapper.readTree(body);
        return root.path("data").path("accessToken").asText();
    }
}
