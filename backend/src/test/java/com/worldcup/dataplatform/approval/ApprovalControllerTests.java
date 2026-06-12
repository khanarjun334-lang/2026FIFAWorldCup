package com.worldcup.dataplatform.approval;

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
class ApprovalControllerTests {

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
                120L, "admin", "Admin User", encoder.encode("correct-password"), true, now, now
        );
        jdbcTemplate.update(
                "INSERT INTO admin_user_roles (id, user_id, role_id, created_at) VALUES (?, ?, ?, ?)",
                220L, 120L, 1L, now
        );
        jdbcTemplate.update(
                "INSERT INTO role_permissions (id, role_id, permission_id, created_at) VALUES (?, ?, ?, ?)",
                320L, 1L, 8L, now
        );
    }

    @Test
    void approvalEndpointsRequireBearerToken() throws Exception {
        mockMvc.perform(get("/api/admin/approvals"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.code").value("UNAUTHORIZED"));
    }

    @Test
    void createsListsApprovesAndRejectsApprovals() throws Exception {
        String token = loginAndExtractToken();

        long approvalId = createApproval(token, "PUBLICATION", "fact", "100", "Publish verified fact");
        long rejectId = createApproval(token, "ROLLBACK", "publication", "PUB-20260613-001", "Rollback batch");

        mockMvc.perform(get("/api/admin/approvals")
                        .header("Authorization", "Bearer " + token)
                        .param("status", "PENDING")
                        .param("targetType", "fact")
                        .param("targetId", "100")
                        .param("page", "1")
                        .param("pageSize", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.list[0].id").value(approvalId));

        mockMvc.perform(get("/api/admin/approvals/{approvalId}", approvalId)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("PENDING"));

        mockMvc.perform(post("/api/admin/approvals/{approvalId}/approve", approvalId)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("reason", "Evidence verified"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("APPROVED"))
                .andExpect(jsonPath("$.data.approvedBy").value("admin"));

        mockMvc.perform(post("/api/admin/approvals/{approvalId}/reject", rejectId)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of("reason", "Snapshot is incomplete"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("REJECTED"))
                .andExpect(jsonPath("$.data.reason").value("Snapshot is incomplete"));
    }

    private long createApproval(
            String token,
            String approvalType,
            String targetType,
            String targetId,
            String reason
    ) throws Exception {
        String body = mockMvc.perform(post("/api/admin/approvals")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(Map.of(
                                "approvalType", approvalType,
                                "targetType", targetType,
                                "targetId", targetId,
                                "reason", reason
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
