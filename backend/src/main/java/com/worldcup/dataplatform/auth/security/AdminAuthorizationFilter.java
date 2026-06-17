package com.worldcup.dataplatform.auth.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.worldcup.dataplatform.auth.dto.CurrentAdminUserResponse;
import com.worldcup.dataplatform.common.api.ApiResponse;
import com.worldcup.dataplatform.common.error.ErrorCode;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 20)
public class AdminAuthorizationFilter extends OncePerRequestFilter {

    private static final String SUPER_ADMIN = "SUPER_ADMIN";

    private final ObjectMapper objectMapper;
    private final AntPathMatcher pathMatcher = new AntPathMatcher();
    private final List<PermissionRule> permissionRules = List.of(
            new PermissionRule("GET", "/api/admin/auth/me", null),
            new PermissionRule("POST", "/api/admin/auth/logout", null),
            new PermissionRule("GET", "/api/admin/dashboard", null),
            new PermissionRule("GET", "/api/admin/data-operations/overview", null),

            new PermissionRule("GET", "/api/admin/users", "user:read"),
            new PermissionRule("POST", "/api/admin/users", "user:write"),
            new PermissionRule("PATCH", "/api/admin/users/**", "user:write"),
            new PermissionRule("PUT", "/api/admin/users/**", "user:write"),
            new PermissionRule("GET", "/api/admin/roles", "role:read"),
            new PermissionRule("GET", "/api/admin/permissions", "permission:read"),
            new PermissionRule("GET", "/api/admin/dictionaries", "dictionary:read"),
            new PermissionRule("GET", "/api/admin/dictionaries/**", "dictionary:read"),
            new PermissionRule("GET", "/api/admin/settings/overview", "dictionary:read"),

            new PermissionRule("GET", "/api/admin/audit-logs", "audit:read"),
            new PermissionRule("GET", "/api/admin/audit-logs/**", "audit:read"),

            new PermissionRule("GET", "/api/admin/sources/**", "source:read"),
            new PermissionRule("POST", "/api/admin/sources/**", "source:write"),
            new PermissionRule("PUT", "/api/admin/sources/**", "source:write"),
            new PermissionRule("PATCH", "/api/admin/sources/**", "source:write"),

            new PermissionRule("GET", "/api/admin/sync-jobs/**", "sync:read"),
            new PermissionRule("POST", "/api/admin/sync-jobs/**", "sync:write"),

            new PermissionRule("GET", "/api/admin/approvals/**", "approval:read"),
            new PermissionRule("POST", "/api/admin/approvals/**", "approval:write"),

            new PermissionRule("GET", "/api/admin/rules/**", "rule:read"),
            new PermissionRule("POST", "/api/admin/rules/**", "rule:write"),
            new PermissionRule("PUT", "/api/admin/rules/**", "rule:write"),
            new PermissionRule("PATCH", "/api/admin/rules/**", "rule:write"),

            new PermissionRule("GET", "/api/admin/facts/*/evidences", "evidence:read"),
            new PermissionRule("POST", "/api/admin/facts/*/evidences", "evidence:write"),
            new PermissionRule("GET", "/api/admin/evidences/**", "evidence:read"),
            new PermissionRule("PUT", "/api/admin/evidences/**", "evidence:write"),

            new PermissionRule("GET", "/api/admin/facts/**", "fact:read"),
            new PermissionRule("POST", "/api/admin/facts/**", "fact:write"),
            new PermissionRule("PUT", "/api/admin/facts/**", "fact:write"),

            new PermissionRule("GET", "/api/admin/entities/**", "fact:read"),
            new PermissionRule("POST", "/api/admin/entities/**", "fact:write"),
            new PermissionRule("PUT", "/api/admin/entities/**", "fact:write"),

            new PermissionRule("GET", "/api/admin/projection-integrity/**", "fact:read"),

            new PermissionRule("GET", "/api/admin/review-tasks/**", "review:read"),
            new PermissionRule("POST", "/api/admin/review-tasks/**", "review:write"),

            new PermissionRule("GET", "/api/admin/publications/**", "publication:read"),
            new PermissionRule("POST", "/api/admin/publications/*/publish", "publication:publish"),
            new PermissionRule("POST", "/api/admin/publications/*/rollback", "publication:rollback")
    );

    public AdminAuthorizationFilter(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        return !path.startsWith("/api/admin/")
                || path.equals("/api/admin/auth/login");
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        CurrentAdminUserResponse currentUser = AdminUserContext.current();
        if (currentUser == null) {
            writeFailure(response, HttpServletResponse.SC_UNAUTHORIZED, ErrorCode.UNAUTHORIZED, "missing access token");
            return;
        }

        PermissionRule rule = requiredRule(request);
        if (rule == null) {
            writeFailure(response, HttpServletResponse.SC_FORBIDDEN, ErrorCode.FORBIDDEN, "permission denied");
            return;
        }
        String requiredPermission = rule.permission();
        if (requiredPermission == null || hasPermission(currentUser, requiredPermission)) {
            filterChain.doFilter(request, response);
            return;
        }

        writeFailure(response, HttpServletResponse.SC_FORBIDDEN, ErrorCode.FORBIDDEN, "permission denied");
    }

    private PermissionRule requiredRule(HttpServletRequest request) {
        String method = request.getMethod();
        String path = request.getRequestURI();
        return permissionRules.stream()
                .filter(rule -> rule.matches(method, path, pathMatcher))
                .findFirst()
                .orElse(null);
    }

    private boolean hasPermission(CurrentAdminUserResponse user, String requiredPermission) {
        return user.roles() != null && user.roles().contains(SUPER_ADMIN)
                || user.permissions() != null && user.permissions().contains(requiredPermission);
    }

    private void writeFailure(
            HttpServletResponse response,
            int status,
            ErrorCode errorCode,
            String message
    ) throws IOException {
        response.setStatus(status);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        objectMapper.writeValue(response.getWriter(), ApiResponse.fail(errorCode, message));
    }

    private record PermissionRule(String method, String pathPattern, String permission) {

        boolean matches(String requestMethod, String requestPath, AntPathMatcher pathMatcher) {
            return method.equalsIgnoreCase(requestMethod) && pathMatcher.match(pathPattern, requestPath);
        }
    }
}
