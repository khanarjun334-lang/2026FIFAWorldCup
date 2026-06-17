package com.worldcup.dataplatform.adminoverview;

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
class AdminDashboardControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void setUpDashboardData() {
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
                101L, "auditor", "Audit User", encoder.encode("correct-password"), true, now, now
        );
        jdbcTemplate.update(
                "INSERT INTO admin_user_roles (id, user_id, role_id, created_at) VALUES (?, ?, ?, ?)",
                202L, 101L, 2L, now
        );
        jdbcTemplate.update(
                "INSERT INTO role_permissions (id, role_id, permission_id, created_at) VALUES (?, ?, ?, ?)",
                301L, 2L, 2L, now
        );

        insertSyncJob(1000L, "team-import", "batch-1", "sync-1", "FAILED", now.minusHours(3));
        insertSyncJob(1001L, "team-import", "batch-1", "sync-2", "DEAD_LETTER", now.minusHours(2));
        insertSyncJob(1002L, "player-import", "batch-2", "sync-3", "SUCCESS", now.minusHours(1));

        insertReviewTask(2000L, "PENDING", now.minusMinutes(50));
        insertReviewTask(2001L, "NEEDS_EVIDENCE", now.minusMinutes(40));
        insertReviewTask(2002L, "APPROVED", now.minusMinutes(30));

        insertPublicationRecord(3000L, "PUBLISHED", "pub-batch-1", now.minusMinutes(20));
        insertPublicationRecord(3001L, "ROLLED_BACK", "pub-batch-2", now.minusMinutes(10));

        insertAuditLog(4000L, "review:approve", "review_task", "2002", now.minusMinutes(5));
        insertAuditLog(4001L, "publication:publish", "publication_record", "3000", now.minusMinutes(1));
    }

    @Test
    void superAdminCanReadDashboardOverview() throws Exception {
        String token = loginAndExtractToken("admin");

        mockMvc.perform(get("/api/admin/dashboard")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.username").value("admin"))
                .andExpect(jsonPath("$.data.sync.available").value(true))
                .andExpect(jsonPath("$.data.sync.total").value(3))
                .andExpect(jsonPath("$.data.sync.statusCounts.FAILED").value(1))
                .andExpect(jsonPath("$.data.sync.statusCounts.DEAD_LETTER").value(1))
                .andExpect(jsonPath("$.data.sync.recent[0].id").value(1002))
                .andExpect(jsonPath("$.data.review.available").value(true))
                .andExpect(jsonPath("$.data.review.statusCounts.PENDING").value(1))
                .andExpect(jsonPath("$.data.review.statusCounts.NEEDS_EVIDENCE").value(1))
                .andExpect(jsonPath("$.data.publication.available").value(true))
                .andExpect(jsonPath("$.data.publication.statusCounts.PUBLISHED").value(1))
                .andExpect(jsonPath("$.data.audit.available").value(true))
                .andExpect(jsonPath("$.data.audit.total").value(2))
                .andExpect(jsonPath("$.data.audit.recent[0].action").value("publication:publish"));
    }

    @Test
    void dashboardDegradesSectionsWhenUserLacksPermissions() throws Exception {
        String token = loginAndExtractToken("auditor");

        mockMvc.perform(get("/api/admin/dashboard")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.username").value("auditor"))
                .andExpect(jsonPath("$.data.permissions[*]", containsInAnyOrder("audit:read")))
                .andExpect(jsonPath("$.data.sync.available").value(false))
                .andExpect(jsonPath("$.data.sync.requiredPermission").value("sync:read"))
                .andExpect(jsonPath("$.data.sync.total").value(0))
                .andExpect(jsonPath("$.data.sync.recent").isArray())
                .andExpect(jsonPath("$.data.review.available").value(false))
                .andExpect(jsonPath("$.data.review.requiredPermission").value("review:read"))
                .andExpect(jsonPath("$.data.publication.available").value(false))
                .andExpect(jsonPath("$.data.publication.requiredPermission").value("publication:read"))
                .andExpect(jsonPath("$.data.audit.available").value(true))
                .andExpect(jsonPath("$.data.audit.total").value(2));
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
                ) VALUES (?, ?, ?, ?, NULL, NULL, ?, ?, NULL)
                """,
                id,
                id,
                "admin",
                status,
                timestamp,
                timestamp
        );
    }

    private void insertPublicationRecord(Long id, String status, String batchId, LocalDateTime timestamp) {
        jdbcTemplate.update(
                """
                INSERT INTO publication_records (
                    id, fact_id, published_version, publish_status, publication_batch_id, snapshot_id,
                    published_at, published_by, publish_note, approval_record_id, created_at, updated_at
                ) VALUES (?, ?, 1, ?, ?, NULL, ?, 'admin', NULL, NULL, ?, ?)
                """,
                id,
                id,
                status,
                batchId,
                timestamp,
                timestamp,
                timestamp
        );
    }

    private void insertAuditLog(
            Long id,
            String action,
            String targetType,
            String targetId,
            LocalDateTime timestamp
    ) {
        jdbcTemplate.update(
                """
                INSERT INTO audit_logs (
                    id, actor, action, target_type, target_id, request_id, trace_id,
                    ip_address, user_agent, before_data, after_data, result, created_at
                ) VALUES (?, 'admin', ?, ?, ?, 'req-1', 'trace-1', '127.0.0.1', 'test', NULL, '{}', 'SUCCESS', ?)
                """,
                id,
                action,
                targetType,
                targetId,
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
