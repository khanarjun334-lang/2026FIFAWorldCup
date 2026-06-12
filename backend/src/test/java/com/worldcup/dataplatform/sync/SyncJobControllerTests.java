package com.worldcup.dataplatform.sync;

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
class SyncJobControllerTests {

    private static final long SOURCE_ID = 9101L;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void setUp() {
        LocalDateTime now = LocalDateTime.now();
        jdbcTemplate.update(
                """
                INSERT INTO evidence_sources (id, name, type, base_url, authority_level, enabled, notes, created_at, updated_at)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """,
                SOURCE_ID, "FIFA", "OFFICIAL", "https://www.fifa.com", 5, true, "Official source", now, now
        );
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        jdbcTemplate.update(
                """
                INSERT INTO admin_users (id, username, display_name, password_hash, enabled, created_at, updated_at)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """,
                110L, "admin", "Admin User", encoder.encode("correct-password"), true, now, now
        );
        jdbcTemplate.update(
                "INSERT INTO admin_user_roles (id, user_id, role_id, created_at) VALUES (?, ?, ?, ?)",
                211L, 110L, 1L, now
        );
        jdbcTemplate.update(
                "INSERT INTO role_permissions (id, role_id, permission_id, created_at) VALUES (?, ?, ?, ?)",
                311L, 1L, 5L, now
        );
    }

    @Test
    void internalEndpointsRunReportRetryAndReplayJobs() throws Exception {
        long jobId = runJob("idem-controller-run", "SYNC-20260613-CTRL-RUN");

        mockMvc.perform(post("/api/internal/sync-jobs/{jobId}/report", jobId)
                        .header("X-Actor", "collector")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "status", "SUCCESS",
                                "retryCount", 0,
                                "retryable", true
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("SUCCESS"));

        long retrySourceJobId = runJob("idem-controller-retry-source", "SYNC-20260613-CTRL-RETRY-SOURCE");
        mockMvc.perform(post("/api/internal/sync-jobs/{jobId}/report", retrySourceJobId)
                        .header("X-Actor", "collector")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "status", "FAILED",
                                "failureType", "SOURCE_TIMEOUT",
                                "errorMessage", "temporary timeout",
                                "retryCount", 1,
                                "retryable", true
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("FAILED"));

        mockMvc.perform(post("/api/internal/sync-jobs/{jobId}/retry", retrySourceJobId)
                        .header("X-Actor", "collector")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "jobBatchId", "SYNC-20260613-CTRL-RETRY",
                                "reason", "temporary timeout recovered"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("PENDING"))
                .andExpect(jsonPath("$.data.retryCount").value(2));

        long deadLetterSourceJobId = runJob("idem-controller-dead-source", "SYNC-20260613-CTRL-DEAD-SOURCE");
        mockMvc.perform(post("/api/internal/sync-jobs/{jobId}/report", deadLetterSourceJobId)
                        .header("X-Actor", "collector")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "status", "FAILED",
                                "failureType", "SOURCE_INVALID",
                                "errorMessage", "source returned invalid payload",
                                "retryCount", 3,
                                "retryable", false
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("DEAD_LETTER"));

        mockMvc.perform(post("/api/internal/sync-jobs/{jobId}/dead-letter/replay", deadLetterSourceJobId)
                        .header("X-Actor", "collector")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "replayFromBatchId", "SYNC-20260613-CTRL-DEAD-SOURCE",
                                "jobBatchId", "SYNC-20260613-CTRL-REPLAY",
                                "reason", "source fixed"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("PENDING"))
                .andExpect(jsonPath("$.data.replayFromBatchId").value("SYNC-20260613-CTRL-DEAD-SOURCE"));
    }

    @Test
    void adminEndpointsRequireBearerTokenAndQueryJobs() throws Exception {
        long jobId = runJob("idem-controller-admin-list", "SYNC-20260613-ADMIN-LIST");

        mockMvc.perform(get("/api/admin/sync-jobs"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHORIZED"));

        String token = loginAndExtractToken();

        mockMvc.perform(get("/api/admin/sync-jobs")
                        .header("Authorization", "Bearer " + token)
                        .param("status", "PENDING")
                        .param("page", "1")
                        .param("pageSize", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.list[0].id").value(jobId));

        mockMvc.perform(get("/api/admin/sync-jobs/{jobId}", jobId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("PENDING"));
    }

    private long runJob(String idempotencyKey, String jobBatchId) throws Exception {
        String body = mockMvc.perform(post("/api/internal/sync-jobs/{jobCode}/run", "player-current-club")
                        .header("X-Actor", "collector")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "jobBatchId", jobBatchId,
                                "idempotencyKey", idempotencyKey,
                                "sourceId", SOURCE_ID,
                                "sourceHash", "hash-" + idempotencyKey,
                                "rawPayload", Map.of("playerId", 100)
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("PENDING"))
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
                                "username", "admin",
                                "password", "correct-password"
                        ))))
                .andReturn()
                .getResponse()
                .getContentAsString();
        JsonNode root = objectMapper.readTree(body);
        return root.path("data").path("accessToken").asText();
    }
}
