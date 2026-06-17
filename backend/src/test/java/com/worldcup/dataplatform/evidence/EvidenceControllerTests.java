package com.worldcup.dataplatform.evidence;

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
class EvidenceControllerTests {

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
                100L, "admin", "Admin User", encoder.encode("correct-password"), true, now, now
        );
        jdbcTemplate.update(
                "INSERT INTO admin_user_roles (id, user_id, role_id, created_at) VALUES (?, ?, ?, ?)",
                201L, 100L, 1L, now
        );
        jdbcTemplate.update(
                "INSERT INTO role_permissions (id, role_id, permission_id, created_at) VALUES (?, ?, ?, ?)",
                301L, 1L, 14L, now
        );
    }

    @Test
    void evidenceEndpointsRequireBearerToken() throws Exception {
        mockMvc.perform(get("/api/admin/evidences"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHORIZED"));
    }

    @Test
    void createsListsReadsAndMarksEvidenceConflict() throws Exception {
        String token = loginAndExtractToken();
        long sourceId = createSource(token);
        long factId = createFact(token);

        long evidenceId = createEvidence(token, factId, sourceId);

        mockMvc.perform(get("/api/admin/facts/{factId}/evidences", factId)
                        .header("Authorization", "Bearer " + token)
                        .param("keyword", "squad")
                        .param("page", "1")
                        .param("pageSize", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.list[0].sourceTitle").value("Official squad update"));

        mockMvc.perform(get("/api/admin/evidences/{evidenceId}", evidenceId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.url").value("https://www.fifa.com/current-club"))
                .andExpect(jsonPath("$.data.rawPayload.currentClub").value("Manchester City"));

        mockMvc.perform(put("/api/admin/evidences/{evidenceId}/conflict", evidenceId)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("conflict", true))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.conflict").value(true));
    }

    @Test
    void listsConflictEvidenceThroughDedicatedEndpoint() throws Exception {
        String token = loginAndExtractToken();
        long sourceId = createSource(token);
        long factId = createFact(token);

        long conflictEvidenceId = createEvidence(
                token,
                factId,
                sourceId,
                "https://www.fifa.com/disputed-current-club",
                "Disputed squad update",
                "The current club claim is disputed by another source.",
                true,
                "Disputed FC"
        );
        createEvidence(
                token,
                factId,
                sourceId,
                "https://www.fifa.com/current-club",
                "Official squad update",
                "The player is listed with Manchester City.",
                false,
                "Manchester City"
        );

        mockMvc.perform(get("/api/admin/evidences/conflicts")
                        .header("Authorization", "Bearer " + token)
                        .param("factId", String.valueOf(factId))
                        .param("sourceId", String.valueOf(sourceId))
                        .param("keyword", "disputed")
                        .param("page", "1")
                        .param("pageSize", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.page").value(1))
                .andExpect(jsonPath("$.data.pageSize").value(10))
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.list[0].id").value(conflictEvidenceId))
                .andExpect(jsonPath("$.data.list[0].sourceTitle").value("Disputed squad update"))
                .andExpect(jsonPath("$.data.list[0].conflict").value(true))
                .andExpect(jsonPath("$.data.list[0].rawPayload.currentClub").value("Disputed FC"))
                .andExpect(jsonPath("$.data.list[1]").doesNotExist());
    }

    private long createEvidence(String token, long factId, long sourceId) throws Exception {
        return createEvidence(
                token,
                factId,
                sourceId,
                "https://www.fifa.com/current-club",
                "Official squad update",
                "The player is listed with Manchester City.",
                false,
                "Manchester City"
        );
    }

    private long createEvidence(
            String token,
            long factId,
            long sourceId,
            String url,
            String sourceTitle,
            String excerpt,
            boolean conflict,
            String currentClub
    ) throws Exception {
        String body = mockMvc.perform(post("/api/admin/facts/{factId}/evidences", factId)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "sourceId", sourceId,
                                "url", url,
                                "sourceTitle", sourceTitle,
                                "excerpt", excerpt,
                                "snapshotUrl", "https://snapshot.example.com/current-club",
                                "capturedAt", "2026-06-13T04:00:00",
                                "reliabilityScore", 0.95,
                                "conflict", conflict,
                                "rawPayload", Map.of("currentClub", currentClub, "source", "FIFA")
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.sourceTitle").value(sourceTitle))
                .andExpect(jsonPath("$.data.conflict").value(conflict))
                .andReturn()
                .getResponse()
                .getContentAsString();
        JsonNode root = objectMapper.readTree(body);
        return root.path("data").path("id").asLong();
    }

    private long createSource(String token) throws Exception {
        String body = mockMvc.perform(post("/api/admin/sources")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "name", "FIFA",
                                "type", "OFFICIAL",
                                "baseUrl", "https://www.fifa.com",
                                "authorityLevel", 5,
                                "enabled", true,
                                "notes", "Official source"
                        ))))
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
