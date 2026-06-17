package com.worldcup.dataplatform.settings;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasItem;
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
class AdminSettingsControllerTests {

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
                "INSERT INTO admin_user_roles (id, user_id, role_id, created_at) VALUES (?, ?, ?, ?)",
                201L, 100L, 1L, now
        );

        jdbcTemplate.update(
                """
                INSERT INTO admin_users (id, username, display_name, password_hash, enabled, created_at, updated_at)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """,
                101L, "settings_user", "Settings User", encoder.encode("correct-password"), true, now, now
        );
        jdbcTemplate.update(
                "INSERT INTO admin_user_roles (id, user_id, role_id, created_at) VALUES (?, ?, ?, ?)",
                202L, 101L, 2L, now
        );
        jdbcTemplate.update(
                "INSERT INTO role_permissions (id, role_id, permission_id, created_at) VALUES (?, ?, ?, ?)",
                301L, 2L, 25L, now
        );

        jdbcTemplate.update(
                """
                INSERT INTO admin_users (id, username, display_name, password_hash, enabled, created_at, updated_at)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """,
                102L, "viewer", "Viewer User", encoder.encode("correct-password"), true, now, now
        );
    }

    @Test
    void superAdminCanReadSettingsOverviewWithoutSecrets() throws Exception {
        String token = loginAndExtractToken("admin");

        mockMvc.perform(get("/api/admin/settings/overview")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.dictionaries.competition_status[*].dictKey", contains("DRAFT", "ACTIVE")))
                .andExpect(jsonPath("$.data.environment.activeProfiles[*]", hasItem("test")))
                .andExpect(jsonPath("$.data.defaultAdmin.checkOnStartup").value(false))
                .andExpect(jsonPath("$.data.defaultAdmin.enabled").value(true))
                .andExpect(jsonPath("$.data.defaultAdmin.username").value("admin"))
                .andExpect(jsonPath("$.data.defaultAdmin.fixedPasswordHashConfigured").value(true))
                .andExpect(jsonPath("$.data.internalAuth.tokenConfigured").value(true))
                .andExpect(jsonPath("$.data.internalAuth.signatureSecretConfigured").value(true))
                .andExpect(jsonPath("$.data.internalAuth.timestampSkewSeconds").value(300))
                .andExpect(jsonPath("$.data.alerting.configured").value(false));
    }

    @Test
    void settingsOverviewRequiresDictionaryReadPermission() throws Exception {
        String settingsToken = loginAndExtractToken("settings_user");
        String viewerToken = loginAndExtractToken("viewer");

        mockMvc.perform(get("/api/admin/settings/overview")
                        .header("Authorization", "Bearer " + settingsToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.dictionaries.source_type[*].dictKey", contains("OFFICIAL", "MEDIA", "DATABASE")));

        mockMvc.perform(get("/api/admin/settings/overview")
                        .header("Authorization", "Bearer " + viewerToken))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("FORBIDDEN"));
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
