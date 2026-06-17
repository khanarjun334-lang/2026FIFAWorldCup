package com.worldcup.dataplatform.auth;

import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.LocalDateTime;
import java.util.List;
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
class AdminUserManagementControllerTests {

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
                101L, "viewer", "Viewer User", encoder.encode("correct-password"), true, now, now
        );
        jdbcTemplate.update(
                "INSERT INTO admin_user_roles (id, user_id, role_id, created_at) VALUES (?, ?, ?, ?)",
                202L, 101L, 2L, now
        );
        jdbcTemplate.update(
                "INSERT INTO role_permissions (id, role_id, permission_id, created_at) VALUES (?, ?, ?, ?)",
                301L, 2L, 22L, now
        );
    }

    @Test
    void createsAdminUserWithRolesAndWritesAuditLog() throws Exception {
        String token = loginAndExtractToken("admin");

        String body = mockMvc.perform(post("/api/admin/users")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "username", "operator",
                                "displayName", "Operator User",
                                "password", "StrongPass123!",
                                "roleIds", List.of(2L)
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.username").value("operator"))
                .andExpect(jsonPath("$.data.displayName").value("Operator User"))
                .andExpect(jsonPath("$.data.enabled").value(true))
                .andExpect(jsonPath("$.data.roles[*].roleCode", containsInAnyOrder("VIEWER")))
                .andReturn()
                .getResponse()
                .getContentAsString();

        JsonNode root = objectMapper.readTree(body);
        long userId = root.path("data").path("id").asLong();
        Integer auditCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM audit_logs WHERE action = 'user:create' AND target_id = ?",
                Integer.class,
                String.valueOf(userId)
        );
        Integer roleCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM admin_user_roles WHERE user_id = ? AND role_id = 2",
                Integer.class,
                userId
        );
        Integer passwordMatches = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM admin_users WHERE id = ? AND password_hash <> ?",
                Integer.class,
                userId,
                "StrongPass123!"
        );
        org.assertj.core.api.Assertions.assertThat(auditCount).isEqualTo(1);
        org.assertj.core.api.Assertions.assertThat(roleCount).isEqualTo(1);
        org.assertj.core.api.Assertions.assertThat(passwordMatches).isEqualTo(1);
    }

    @Test
    void updatesUserEnabledFlagAndRoles() throws Exception {
        String token = loginAndExtractToken("admin");
        long userId = createOperator(token);

        mockMvc.perform(patch("/api/admin/users/{userId}/enabled", userId)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("enabled", false))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(userId))
                .andExpect(jsonPath("$.data.enabled").value(false));

        mockMvc.perform(put("/api/admin/users/{userId}/roles", userId)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("roleIds", List.of(1L)))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(userId))
                .andExpect(jsonPath("$.data.roles[*].roleCode", containsInAnyOrder("SUPER_ADMIN")));

        Integer roleCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM admin_user_roles WHERE user_id = ? AND role_id = 1",
                Integer.class,
                userId
        );
        Integer auditCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM audit_logs WHERE target_type = 'admin_user' AND target_id = ?",
                Integer.class,
                String.valueOf(userId)
        );
        org.assertj.core.api.Assertions.assertThat(roleCount).isEqualTo(1);
        org.assertj.core.api.Assertions.assertThat(auditCount).isGreaterThanOrEqualTo(3);
    }

    @Test
    void userWriteEndpointsRequireUserWritePermission() throws Exception {
        String token = loginAndExtractToken("viewer");

        mockMvc.perform(post("/api/admin/users")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "username", "blocked",
                                "displayName", "Blocked User",
                                "password", "StrongPass123!",
                                "roleIds", List.of(2L)
                        ))))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("FORBIDDEN"));
    }

    @Test
    void userCannotDisableSelf() throws Exception {
        String token = loginAndExtractToken("admin");
        insertSecondSuperAdmin();

        mockMvc.perform(patch("/api/admin/users/{userId}/enabled", 100L)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("enabled", false))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("CONFLICT"));

        Boolean enabled = jdbcTemplate.queryForObject(
                "SELECT enabled FROM admin_users WHERE id = 100",
                Boolean.class
        );
        org.assertj.core.api.Assertions.assertThat(enabled).isTrue();
    }

    @Test
    void userCannotRemoveOwnSuperAdminRole() throws Exception {
        String token = loginAndExtractToken("admin");
        insertSecondSuperAdmin();

        mockMvc.perform(put("/api/admin/users/{userId}/roles", 100L)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("roleIds", List.of(2L)))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("CONFLICT"));

        Integer roleCount = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM admin_user_roles WHERE user_id = 100 AND role_id = 1",
                Integer.class
        );
        org.assertj.core.api.Assertions.assertThat(roleCount).isEqualTo(1);
    }

    @Test
    void userCannotDisableOrDemoteLastEnabledSuperAdmin() throws Exception {
        grantViewerUserWritePermission();
        String token = loginAndExtractToken("viewer");

        mockMvc.perform(patch("/api/admin/users/{userId}/enabled", 100L)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("enabled", false))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("CONFLICT"));

        mockMvc.perform(put("/api/admin/users/{userId}/roles", 100L)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("roleIds", List.of(2L)))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("CONFLICT"));

        Integer enabledSuperAdminCount = jdbcTemplate.queryForObject(
                """
                SELECT COUNT(*)
                FROM admin_users u
                JOIN admin_user_roles ur ON ur.user_id = u.id
                JOIN roles r ON r.id = ur.role_id
                WHERE u.enabled = TRUE AND r.role_code = 'SUPER_ADMIN'
                """,
                Integer.class
        );
        org.assertj.core.api.Assertions.assertThat(enabledSuperAdminCount).isEqualTo(1);
    }

    private long createOperator(String token) throws Exception {
        String body = mockMvc.perform(post("/api/admin/users")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "username", "operator",
                                "displayName", "Operator User",
                                "password", "StrongPass123!",
                                "roleIds", List.of(2L)
                        ))))
                .andReturn()
                .getResponse()
                .getContentAsString();
        JsonNode root = objectMapper.readTree(body);
        return root.path("data").path("id").asLong();
    }

    private void insertSecondSuperAdmin() {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        LocalDateTime now = LocalDateTime.now();
        jdbcTemplate.update(
                """
                INSERT INTO admin_users (id, username, display_name, password_hash, enabled, created_at, updated_at)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """,
                102L, "owner", "Owner User", encoder.encode("correct-password"), true, now, now
        );
        jdbcTemplate.update(
                "INSERT INTO admin_user_roles (id, user_id, role_id, created_at) VALUES (?, ?, ?, ?)",
                203L, 102L, 1L, now
        );
    }

    private void grantViewerUserWritePermission() {
        jdbcTemplate.update(
                "INSERT INTO role_permissions (id, role_id, permission_id, created_at) VALUES (?, ?, ?, ?)",
                302L, 2L, 26L, LocalDateTime.now()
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
