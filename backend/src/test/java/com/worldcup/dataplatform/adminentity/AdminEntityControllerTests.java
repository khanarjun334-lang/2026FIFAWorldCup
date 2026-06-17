package com.worldcup.dataplatform.adminentity;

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
class AdminEntityControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void setUpUsers() {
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
                """
                INSERT INTO admin_users (id, username, display_name, password_hash, enabled, created_at, updated_at)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """,
                101L, "viewer", "Viewer User", encoder.encode("correct-password"), true, now, now
        );
        jdbcTemplate.update(
                "INSERT INTO admin_user_roles (id, user_id, role_id, created_at) VALUES (?, ?, ?, ?)",
                201L, 100L, 1L, now
        );
        jdbcTemplate.update(
                "INSERT INTO admin_user_roles (id, user_id, role_id, created_at) VALUES (?, ?, ?, ?)",
                202L, 101L, 2L, now
        );
        jdbcTemplate.update(
                "INSERT INTO role_permissions (id, role_id, permission_id, created_at) VALUES (?, ?, ?, ?)",
                301L, 2L, 2L, now
        );
    }

    @Test
    void adminEntityEndpointsRequireBearerToken() throws Exception {
        mockMvc.perform(get("/api/admin/entities/player"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHORIZED"));
    }

    @Test
    void adminEntityEndpointsRequireFactPermission() throws Exception {
        String token = loginAndExtractToken("viewer");

        mockMvc.perform(get("/api/admin/entities/player")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("FORBIDDEN"));

        mockMvc.perform(post("/api/admin/entities/player")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "entityId", "100",
                                "fields", Map.of("name", "Lionel Messi")
                        ))))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("FORBIDDEN"));
    }

    @Test
    void createsListsFindsAndUpdatesTypedAdminEntity() throws Exception {
        String token = loginAndExtractToken("admin");

        mockMvc.perform(post("/api/admin/entities/player")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "entityId", "100",
                                "fields", Map.of(
                                        "name", "Lionel Messi",
                                        "current_club", "Inter Miami",
                                        "injury_status", "HEALTHY"
                                ),
                                "sourceHash", "hash-admin-player-controller-1",
                                "confidence", 0.95,
                                "summary", "Admin player draft"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.entityType").value("PLAYER"))
                .andExpect(jsonPath("$.data.entityId").value("100"))
                .andExpect(jsonPath("$.data.displayName").value("Lionel Messi"))
                .andExpect(jsonPath("$.data.reviewState").value("PENDING"))
                .andExpect(jsonPath("$.data.publishState").value("DRAFT"))
                .andExpect(jsonPath("$.data.fields.name").value("Lionel Messi"))
                .andExpect(jsonPath("$.data.fields.current_club").value("Inter Miami"));

        mockMvc.perform(get("/api/admin/entities/player")
                        .header("Authorization", "Bearer " + token)
                        .param("keyword", "messi")
                        .param("page", "1")
                        .param("pageSize", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.list[0].entityId").value("100"))
                .andExpect(jsonPath("$.data.list[0].displayName").value("Lionel Messi"));

        mockMvc.perform(get("/api/admin/entities/player/{entityId}", "100")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.fields.injury_status").value("HEALTHY"))
                .andExpect(jsonPath("$.data.facts[0].sourceFactId").doesNotExist());

        mockMvc.perform(put("/api/admin/entities/player/{entityId}", "100")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "fields", Map.of("current_club", "Inter Miami CF"),
                                "sourceHash", "hash-admin-player-controller-2",
                                "confidence", 0.96,
                                "summary", "Admin player update"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.fields.current_club").value("Inter Miami CF"))
                .andExpect(jsonPath("$.data.reviewState").value("PENDING"))
                .andExpect(jsonPath("$.data.publishState").value("DRAFT"));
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
