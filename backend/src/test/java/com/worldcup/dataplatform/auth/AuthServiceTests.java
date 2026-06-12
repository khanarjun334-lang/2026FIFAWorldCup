package com.worldcup.dataplatform.auth;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.worldcup.dataplatform.auth.dto.AuthLoginRequest;
import com.worldcup.dataplatform.auth.dto.AuthLoginResponse;
import com.worldcup.dataplatform.auth.dto.CurrentAdminUserResponse;
import com.worldcup.dataplatform.auth.service.AuthService;
import com.worldcup.dataplatform.common.error.BusinessException;
import com.worldcup.dataplatform.common.error.ErrorCode;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.jdbc.Sql;

@SpringBootTest
@ActiveProfiles("test")
@Sql("/sql/foundation-test-schema.sql")
class AuthServiceTests {

    @Autowired
    private AuthService authService;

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
                101L, "disabled", "Disabled User", encoder.encode("correct-password"), false, now, now
        );
        jdbcTemplate.update(
                "INSERT INTO admin_user_roles (id, user_id, role_id, created_at) VALUES (?, ?, ?, ?)",
                201L, 100L, 1L, now
        );
        jdbcTemplate.update(
                "INSERT INTO role_permissions (id, role_id, permission_id, created_at) VALUES (?, ?, ?, ?)",
                301L, 1L, 1L, now
        );
        jdbcTemplate.update(
                "INSERT INTO role_permissions (id, role_id, permission_id, created_at) VALUES (?, ?, ?, ?)",
                302L, 1L, 2L, now
        );
    }

    @Test
    void loginReturnsTokenAndCurrentUserData() {
        AuthLoginResponse response = authService.login(new AuthLoginRequest("admin", "correct-password"));

        assertThat(response.accessToken()).isNotBlank();
        assertThat(response.user().username()).isEqualTo("admin");
        assertThat(response.user().roles()).containsExactly("SUPER_ADMIN");
        assertThat(response.user().permissions()).containsExactlyInAnyOrder("competition:read", "audit:read");
        assertThat(response.expiresAt()).isAfter(LocalDateTime.now());
    }

    @Test
    void loginRejectsWrongPassword() {
        assertThatThrownBy(() -> authService.login(new AuthLoginRequest("admin", "bad-password")))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.UNAUTHORIZED);
    }

    @Test
    void loginRejectsDisabledUser() {
        assertThatThrownBy(() -> authService.login(new AuthLoginRequest("disabled", "correct-password")))
                .isInstanceOf(BusinessException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.FORBIDDEN);
    }

    @Test
    void currentUserLoadsFromValidToken() {
        AuthLoginResponse login = authService.login(new AuthLoginRequest("admin", "correct-password"));

        CurrentAdminUserResponse currentUser = authService.currentUser(login.accessToken());

        assertThat(currentUser.username()).isEqualTo("admin");
        assertThat(currentUser.roles()).containsExactly("SUPER_ADMIN");
        assertThat(currentUser.permissions()).containsExactlyInAnyOrder("competition:read", "audit:read");
    }
}
