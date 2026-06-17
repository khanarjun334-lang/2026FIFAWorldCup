package com.worldcup.dataplatform.auth.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.worldcup.dataplatform.audit.dto.AuditLogRecordCommand;
import com.worldcup.dataplatform.audit.service.AuditLogService;
import com.worldcup.dataplatform.auth.dto.AdminUserCreateRequest;
import com.worldcup.dataplatform.auth.dto.AdminUserEnabledRequest;
import com.worldcup.dataplatform.auth.dto.AdminUserManagementResponse;
import com.worldcup.dataplatform.auth.dto.AdminUserMutationContext;
import com.worldcup.dataplatform.auth.dto.AdminUserRoleUpdateRequest;
import com.worldcup.dataplatform.auth.dto.RoleResponse;
import com.worldcup.dataplatform.auth.mapper.AdminUserMapper;
import com.worldcup.dataplatform.auth.mapper.RoleMapper;
import com.worldcup.dataplatform.auth.model.AdminUser;
import com.worldcup.dataplatform.auth.model.Role;
import com.worldcup.dataplatform.common.error.BusinessException;
import com.worldcup.dataplatform.common.error.ErrorCode;
import com.worldcup.dataplatform.common.id.IdGenerator;
import java.time.LocalDateTime;
import java.util.LinkedHashSet;
import java.util.List;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class AdminUserManagementService {

    private static final String SUPER_ADMIN = "SUPER_ADMIN";

    private final AdminUserMapper adminUserMapper;
    private final RoleMapper roleMapper;
    private final AuditLogService auditLogService;
    private final IdGenerator idGenerator;
    private final PasswordEncoder passwordEncoder;
    private final ObjectMapper objectMapper;

    public AdminUserManagementService(
            AdminUserMapper adminUserMapper,
            RoleMapper roleMapper,
            AuditLogService auditLogService,
            IdGenerator idGenerator,
            PasswordEncoder passwordEncoder,
            ObjectMapper objectMapper
    ) {
        this.adminUserMapper = adminUserMapper;
        this.roleMapper = roleMapper;
        this.auditLogService = auditLogService;
        this.idGenerator = idGenerator;
        this.passwordEncoder = passwordEncoder;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public AdminUserManagementResponse create(AdminUserCreateRequest request, AdminUserMutationContext context) {
        validateCreateRequest(request);
        if (adminUserMapper.selectByUsername(request.username().trim()) != null) {
            throw new BusinessException(ErrorCode.CONFLICT, "username already exists");
        }
        List<Long> roleIds = normalizeAndValidateRoleIds(request.roleIds());

        LocalDateTime now = LocalDateTime.now();
        AdminUser user = new AdminUser();
        user.setId(idGenerator.nextId());
        user.setUsername(request.username().trim());
        user.setDisplayName(request.displayName().trim());
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setEnabled(true);
        user.setCreatedAt(now);
        user.setUpdatedAt(now);

        adminUserMapper.insert(user);
        replaceRoles(user.getId(), roleIds, now);

        AdminUserManagementResponse response = toResponse(requireUser(user.getId()));
        recordAudit("user:create", user.getId(), null, response, context);
        return response;
    }

    @Transactional
    public AdminUserManagementResponse updateEnabled(
            Long userId,
            AdminUserEnabledRequest request,
            AdminUserMutationContext context
    ) {
        validateUserId(userId);
        if (request.enabled() == null) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "enabled is required");
        }
        AdminUserManagementResponse before = toResponse(requireUser(userId));
        if (Boolean.FALSE.equals(request.enabled())) {
            ensureNotSelf(userId, context, "cannot disable current user");
            ensureNotRemovingLastEnabledSuperAdmin(before);
        }

        adminUserMapper.updateEnabled(userId, request.enabled(), LocalDateTime.now());

        AdminUserManagementResponse after = toResponse(requireUser(userId));
        recordAudit("user:enabled:update", userId, before, after, context);
        return after;
    }

    @Transactional
    public AdminUserManagementResponse updateRoles(
            Long userId,
            AdminUserRoleUpdateRequest request,
            AdminUserMutationContext context
    ) {
        validateUserId(userId);
        AdminUserManagementResponse before = toResponse(requireUser(userId));
        List<Long> roleIds = normalizeAndValidateRoleIds(request.roleIds());
        if (hasRole(before, SUPER_ADMIN) && !containsRoleCode(roleIds, SUPER_ADMIN)) {
            ensureNotSelf(userId, context, "cannot remove current user's super admin role");
            ensureNotRemovingLastEnabledSuperAdmin(before);
        }

        replaceRoles(userId, roleIds, LocalDateTime.now());

        AdminUserManagementResponse after = toResponse(requireUser(userId));
        recordAudit("user:roles:update", userId, before, after, context);
        return after;
    }

    private void validateCreateRequest(AdminUserCreateRequest request) {
        if (!StringUtils.hasText(request.username())) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "username is required");
        }
        if (!StringUtils.hasText(request.displayName())) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "displayName is required");
        }
        if (!StringUtils.hasText(request.password())) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "password is required");
        }
    }

    private void validateUserId(Long userId) {
        if (userId == null || userId < 1) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "userId is invalid");
        }
    }

    private List<Long> normalizeAndValidateRoleIds(List<Long> roleIds) {
        if (roleIds == null || roleIds.isEmpty()) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "roleIds is required");
        }
        List<Long> normalized = new LinkedHashSet<>(roleIds).stream().toList();
        for (Long roleId : normalized) {
            if (roleId == null || roleId < 1 || roleMapper.selectById(roleId) == null) {
                throw new BusinessException(ErrorCode.BAD_REQUEST, "roleId is invalid");
            }
        }
        return normalized;
    }

    private void replaceRoles(Long userId, List<Long> roleIds, LocalDateTime now) {
        adminUserMapper.deleteRolesByUserId(userId);
        for (Long roleId : roleIds) {
            adminUserMapper.insertUserRole(idGenerator.nextId(), userId, roleId, now);
        }
    }

    private AdminUser requireUser(Long userId) {
        AdminUser user = adminUserMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ErrorCode.NOT_FOUND, "admin user not found");
        }
        return user;
    }

    private AdminUserManagementResponse toResponse(AdminUser user) {
        return new AdminUserManagementResponse(
                user.getId(),
                user.getUsername(),
                user.getDisplayName(),
                user.getEnabled(),
                roleMapper.selectByUserId(user.getId())
                        .stream()
                        .map(this::toRoleResponse)
                        .toList(),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }

    private RoleResponse toRoleResponse(Role role) {
        return new RoleResponse(role.getId(), role.getRoleCode(), role.getRoleName(), role.getDescription());
    }

    private void ensureNotSelf(Long userId, AdminUserMutationContext context, String message) {
        if (context != null && userId.equals(context.actorUserId())) {
            throw new BusinessException(ErrorCode.CONFLICT, message);
        }
    }

    private void ensureNotRemovingLastEnabledSuperAdmin(AdminUserManagementResponse before) {
        if (!Boolean.TRUE.equals(before.enabled()) || !hasRole(before, SUPER_ADMIN)) {
            return;
        }
        if (adminUserMapper.countEnabledUsersByRoleCode(SUPER_ADMIN) <= 1) {
            throw new BusinessException(ErrorCode.CONFLICT, "at least one enabled super admin is required");
        }
    }

    private boolean containsRoleCode(List<Long> roleIds, String roleCode) {
        for (Long roleId : roleIds) {
            Role role = roleMapper.selectById(roleId);
            if (role != null && roleCode.equals(role.getRoleCode())) {
                return true;
            }
        }
        return false;
    }

    private boolean hasRole(AdminUserManagementResponse user, String roleCode) {
        return user.roles().stream().anyMatch(role -> roleCode.equals(role.roleCode()));
    }

    private void recordAudit(
            String action,
            Long userId,
            AdminUserManagementResponse before,
            AdminUserManagementResponse after,
            AdminUserMutationContext context
    ) {
        auditLogService.record(new AuditLogRecordCommand(
                StringUtils.hasText(context.actor()) ? context.actor() : "unknown",
                action,
                "admin_user",
                String.valueOf(userId),
                context.requestId(),
                context.traceId(),
                context.ipAddress(),
                context.userAgent(),
                before == null ? null : toJson(before),
                after == null ? null : toJson(after),
                "SUCCESS"
        ));
    }

    private String toJson(Object value) {
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException exception) {
            throw new BusinessException(ErrorCode.INTERNAL_ERROR, "failed to serialize admin user audit payload");
        }
    }
}
