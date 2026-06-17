package com.worldcup.dataplatform.sync;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.HexFormat;
import java.util.Map;
import java.util.UUID;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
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
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Sql("/sql/foundation-test-schema.sql")
class SyncJobControllerTests {

    private static final long SOURCE_ID = 9101L;
    private static final String INTERNAL_TOKEN = "internal-test-token";
    private static final String INTERNAL_SECRET = "internal-test-secret";
    private static final String HMAC_ALGORITHM = "HmacSHA256";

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
                """
                INSERT INTO admin_users (id, username, display_name, password_hash, enabled, created_at, updated_at)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """,
                111L, "sync-reader", "Sync Reader", encoder.encode("correct-password"), true, now, now
        );
        jdbcTemplate.update(
                "INSERT INTO admin_user_roles (id, user_id, role_id, created_at) VALUES (?, ?, ?, ?)",
                211L, 110L, 1L, now
        );
        jdbcTemplate.update(
                "INSERT INTO admin_user_roles (id, user_id, role_id, created_at) VALUES (?, ?, ?, ?)",
                212L, 111L, 2L, now
        );
        jdbcTemplate.update(
                "INSERT INTO role_permissions (id, role_id, permission_id, created_at) VALUES (?, ?, ?, ?)",
                311L, 1L, 5L, now
        );
        jdbcTemplate.update(
                "INSERT INTO role_permissions (id, role_id, permission_id, created_at) VALUES (?, ?, ?, ?)",
                312L, 2L, 5L, now
        );
    }

    @Test
    void internalEndpointsRequireBearerTokenAndSignature() throws Exception {
        mockMvc.perform(post("/api/internal/sync-jobs/{jobCode}/run", "player-current-club")
                        .header("X-Actor", "collector")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "jobBatchId", "SYNC-20260614-UNSIGNED",
                                "idempotencyKey", "idem-controller-unsigned",
                                "sourceId", SOURCE_ID
                        ))))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHORIZED"));
    }

    @Test
    void internalEndpointsRejectInvalidSignature() throws Exception {
        mockMvc.perform(post("/api/internal/sync-jobs/{jobCode}/run", "player-current-club")
                        .header("Authorization", "Bearer internal-test-token")
                        .header("X-Signature", "bad-signature")
                        .header("X-Timestamp", String.valueOf(Instant.now().getEpochSecond()))
                        .header("X-Nonce", "nonce-invalid-signature")
                        .header("X-Actor", "collector")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "jobBatchId", "SYNC-20260614-BAD-SIGNATURE",
                                "idempotencyKey", "idem-controller-bad-signature",
                                "sourceId", SOURCE_ID
                        ))))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("SIGNATURE_INVALID"));
    }

    @Test
    void internalEndpointsRejectBodyTampering() throws Exception {
        String path = "/api/internal/sync-jobs/player-current-club/run";
        String signedBody = objectMapper.writeValueAsString(Map.of(
                "jobBatchId", "SYNC-20260615-BODY-SIGNED",
                "idempotencyKey", "idem-controller-body-signed",
                "sourceId", SOURCE_ID
        ));
        String tamperedBody = objectMapper.writeValueAsString(Map.of(
                "jobBatchId", "SYNC-20260615-BODY-TAMPERED",
                "idempotencyKey", "idem-controller-body-tampered",
                "sourceId", SOURCE_ID
        ));

        mockMvc.perform(signedInternalPost(path, signedBody)
                        .header("X-Actor", "collector")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(tamperedBody))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("SIGNATURE_INVALID"));
    }

    @Test
    void internalEndpointsRejectQueryTampering() throws Exception {
        String path = "/api/internal/sync-jobs/player-current-club/run";
        String body = objectMapper.writeValueAsString(Map.of(
                "jobBatchId", "SYNC-20260615-QUERY-TAMPERED",
                "idempotencyKey", "idem-controller-query-tampered",
                "sourceId", SOURCE_ID
        ));

        mockMvc.perform(signedInternalPost(path, path + "?debug=true", body, "nonce-query-tampered-" + UUID.randomUUID())
                        .header("X-Actor", "collector")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("SIGNATURE_INVALID"));
    }

    @Test
    void internalEndpointsRejectReplayedNonce() throws Exception {
        String path = "/api/internal/sync-jobs/player-current-club/run";
        String body = objectMapper.writeValueAsString(Map.of(
                "jobBatchId", "SYNC-20260615-REPLAY",
                "idempotencyKey", "idem-controller-replay",
                "sourceId", SOURCE_ID
        ));
        String nonce = "nonce-replay-" + UUID.randomUUID();

        mockMvc.perform(signedInternalPost(path, path, body, nonce)
                        .header("X-Actor", "collector")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk());

        mockMvc.perform(signedInternalPost(path, path, body, nonce)
                        .header("X-Actor", "collector")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("SIGNATURE_INVALID"));
    }

    @Test
    void internalEndpointsRunReportRetryAndReplayJobs() throws Exception {
        long jobId = runJob("idem-controller-run", "SYNC-20260613-CTRL-RUN");

        String reportSuccessPath = "/api/internal/sync-jobs/" + jobId + "/report";
        String reportSuccessBody = objectMapper.writeValueAsString(Map.of(
                "status", "SUCCESS",
                "retryCount", 0,
                "retryable", true
        ));
        mockMvc.perform(signedInternalPost(reportSuccessPath, reportSuccessBody)
                        .header("X-Actor", "collector")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(reportSuccessBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("SUCCESS"));

        long retrySourceJobId = runJob("idem-controller-retry-source", "SYNC-20260613-CTRL-RETRY-SOURCE");
        String reportFailedPath = "/api/internal/sync-jobs/" + retrySourceJobId + "/report";
        String reportFailedBody = objectMapper.writeValueAsString(Map.of(
                "status", "FAILED",
                "failureType", "SOURCE_TIMEOUT",
                "errorMessage", "temporary timeout",
                "retryCount", 1,
                "retryable", true
        ));
        mockMvc.perform(signedInternalPost(reportFailedPath, reportFailedBody)
                        .header("X-Actor", "collector")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(reportFailedBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("FAILED"));

        String retryPath = "/api/internal/sync-jobs/" + retrySourceJobId + "/retry";
        String retryBody = objectMapper.writeValueAsString(Map.of(
                "jobBatchId", "SYNC-20260613-CTRL-RETRY",
                "reason", "temporary timeout recovered"
        ));
        mockMvc.perform(signedInternalPost(retryPath, retryBody)
                        .header("X-Actor", "collector")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(retryBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("PENDING"))
                .andExpect(jsonPath("$.data.retryCount").value(2));

        long deadLetterSourceJobId = runJob("idem-controller-dead-source", "SYNC-20260613-CTRL-DEAD-SOURCE");
        String reportDeadLetterPath = "/api/internal/sync-jobs/" + deadLetterSourceJobId + "/report";
        String reportDeadLetterBody = objectMapper.writeValueAsString(Map.of(
                "status", "FAILED",
                "failureType", "SOURCE_INVALID",
                "errorMessage", "source returned invalid payload",
                "retryCount", 3,
                "retryable", false
        ));
        mockMvc.perform(signedInternalPost(reportDeadLetterPath, reportDeadLetterBody)
                        .header("X-Actor", "collector")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(reportDeadLetterBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("DEAD_LETTER"));

        String replayPath = "/api/internal/sync-jobs/" + deadLetterSourceJobId + "/dead-letter/replay";
        String replayBody = objectMapper.writeValueAsString(Map.of(
                "replayFromBatchId", "SYNC-20260613-CTRL-DEAD-SOURCE",
                "jobBatchId", "SYNC-20260613-CTRL-REPLAY",
                "reason", "source fixed"
        ));
        mockMvc.perform(signedInternalPost(replayPath, replayBody)
                        .header("X-Actor", "collector")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(replayBody))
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

        String token = loginAndExtractToken("admin");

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

    @Test
    void adminSyncWriteEndpointsRequireSyncWritePermission() throws Exception {
        long retrySourceJobId = runFailedJob("idem-controller-admin-write-source", "SYNC-20260616-ADMIN-WRITE-SOURCE");
        String retryBody = objectMapper.writeValueAsString(Map.of(
                "jobBatchId", "SYNC-20260616-ADMIN-WRITE-RETRY",
                "reason", "operator retry"
        ));

        mockMvc.perform(post("/api/admin/sync-jobs/{jobId}/retry", retrySourceJobId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(retryBody))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHORIZED"));

        String readerToken = loginAndExtractToken("sync-reader");
        mockMvc.perform(post("/api/admin/sync-jobs/{jobId}/retry", retrySourceJobId)
                        .header("Authorization", "Bearer " + readerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(retryBody))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("FORBIDDEN"));
    }

    @Test
    void adminSyncWriteEndpointsRetryAndReplayJobsWithoutInternalSignature() throws Exception {
        String token = loginAndExtractToken("admin");
        long retrySourceJobId = runFailedJob("idem-controller-admin-retry-source", "SYNC-20260616-ADMIN-RETRY-SOURCE");
        String retryBody = objectMapper.writeValueAsString(Map.of(
                "jobBatchId", "SYNC-20260616-ADMIN-RETRY",
                "reason", "operator confirmed source recovered"
        ));

        mockMvc.perform(post("/api/admin/sync-jobs/{jobId}/retry", retrySourceJobId)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(retryBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("PENDING"))
                .andExpect(jsonPath("$.data.retryCount").value(2));

        long retryAuditCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM audit_logs WHERE actor = 'admin' AND action = 'sync:retry'",
                Long.class
        );
        assertThat(retryAuditCount).isEqualTo(1L);

        long deadLetterSourceJobId = runDeadLetterJob("idem-controller-admin-dead-source", "SYNC-20260616-ADMIN-DEAD-SOURCE");
        String replayBody = objectMapper.writeValueAsString(Map.of(
                "replayFromBatchId", "SYNC-20260616-ADMIN-DEAD-SOURCE",
                "jobBatchId", "SYNC-20260616-ADMIN-REPLAY",
                "reason", "operator fixed source payload"
        ));

        mockMvc.perform(post("/api/admin/sync-jobs/{jobId}/dead-letter/replay", deadLetterSourceJobId)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(replayBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("PENDING"))
                .andExpect(jsonPath("$.data.replayFromBatchId").value("SYNC-20260616-ADMIN-DEAD-SOURCE"));

        long replayAuditCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM audit_logs WHERE actor = 'admin' AND action = 'sync:dead-letter-replay'",
                Long.class
        );
        assertThat(replayAuditCount).isEqualTo(1L);
    }

    private long runFailedJob(String idempotencyKey, String jobBatchId) throws Exception {
        long jobId = runJob(idempotencyKey, jobBatchId);
        String path = "/api/internal/sync-jobs/" + jobId + "/report";
        String body = objectMapper.writeValueAsString(Map.of(
                "status", "FAILED",
                "failureType", "SOURCE_TIMEOUT",
                "errorMessage", "temporary timeout",
                "retryCount", 1,
                "retryable", true
        ));
        mockMvc.perform(signedInternalPost(path, body)
                        .header("X-Actor", "collector")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("FAILED"));
        return jobId;
    }

    private long runDeadLetterJob(String idempotencyKey, String jobBatchId) throws Exception {
        long jobId = runJob(idempotencyKey, jobBatchId);
        String path = "/api/internal/sync-jobs/" + jobId + "/report";
        String body = objectMapper.writeValueAsString(Map.of(
                "status", "FAILED",
                "failureType", "SOURCE_INVALID",
                "errorMessage", "source returned invalid payload",
                "retryCount", 3,
                "retryable", false
        ));
        mockMvc.perform(signedInternalPost(path, body)
                        .header("X-Actor", "collector")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("DEAD_LETTER"));
        return jobId;
    }

    private long runJob(String idempotencyKey, String jobBatchId) throws Exception {
        String path = "/api/internal/sync-jobs/player-current-club/run";
        String requestBody = objectMapper.writeValueAsString(Map.of(
                "jobBatchId", jobBatchId,
                "idempotencyKey", idempotencyKey,
                "sourceId", SOURCE_ID,
                "sourceHash", "hash-" + idempotencyKey,
                "rawPayload", Map.of("playerId", 100)
        ));
        String body = mockMvc.perform(signedInternalPost(path, requestBody)
                        .header("X-Actor", "collector")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("PENDING"))
                .andReturn()
                .getResponse()
                .getContentAsString();
        JsonNode root = objectMapper.readTree(body);
        return root.path("data").path("id").asLong();
    }

    private MockHttpServletRequestBuilder signedInternalPost(String path, String body) throws Exception {
        return signedInternalPost(path, path, body, "nonce-" + UUID.randomUUID());
    }

    private MockHttpServletRequestBuilder signedInternalPost(
            String signedPath,
            String requestPath,
            String body,
            String nonce
    ) throws Exception {
        String timestamp = String.valueOf(Instant.now().getEpochSecond());
        String signature = hmacSha256Hex(canonicalRequest("POST", signedPath, body, timestamp, nonce));
        return post(requestPath)
                .header("Authorization", "Bearer " + INTERNAL_TOKEN)
                .header("X-Signature", signature)
                .header("X-Timestamp", timestamp)
                .header("X-Nonce", nonce);
    }

    private String canonicalRequest(String method, String pathWithQuery, String body, String timestamp, String nonce)
            throws Exception {
        return timestamp + "\n"
                + nonce + "\n"
                + method + "\n"
                + pathWithQuery + "\n"
                + sha256Hex(body.getBytes(StandardCharsets.UTF_8));
    }

    private String sha256Hex(byte[] value) throws Exception {
        return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(value));
    }

    private String hmacSha256Hex(String value) throws Exception {
        Mac mac = Mac.getInstance(HMAC_ALGORITHM);
        mac.init(new SecretKeySpec(INTERNAL_SECRET.getBytes(StandardCharsets.UTF_8), HMAC_ALGORITHM));
        return HexFormat.of().formatHex(mac.doFinal(value.getBytes(StandardCharsets.UTF_8)));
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
