package com.worldcup.dataplatform.fact;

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
class FactControllerTests {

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
                301L, 1L, 12L, now
        );
    }

    @Test
    void factEndpointsRequireBearerToken() throws Exception {
        mockMvc.perform(get("/api/admin/facts"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHORIZED"));
    }

    @Test
    void createsListsAndUpdatesFactState() throws Exception {
        String token = loginAndExtractToken();

        long factId = createFact(token);

        mockMvc.perform(get("/api/admin/facts/{factId}", factId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.entityType").value("PLAYER"))
                .andExpect(jsonPath("$.data.reviewState").value("PENDING"))
                .andExpect(jsonPath("$.data.publishState").value("DRAFT"));

        mockMvc.perform(get("/api/admin/facts")
                        .header("Authorization", "Bearer " + token)
                        .param("entityType", "PLAYER")
                        .param("entityId", "100")
                        .param("factKey", "current_club")
                        .param("reviewState", "PENDING")
                        .param("publishState", "DRAFT")
                        .param("keyword", "club")
                        .param("page", "1")
                        .param("pageSize", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.list[0].factKey").value("current_club"));

        mockMvc.perform(put("/api/admin/facts/{factId}/state", factId)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "reviewState", "APPROVED",
                                "publishState", "PUBLISHED",
                                "summary", "Verified by official data feed"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.reviewState").value("APPROVED"))
                .andExpect(jsonPath("$.data.publishState").value("PUBLISHED"))
                .andExpect(jsonPath("$.data.summary").value("Verified by official data feed"));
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
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.factKey").value("current_club"))
                .andExpect(jsonPath("$.data.valueJson.value").value("Manchester City"))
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
