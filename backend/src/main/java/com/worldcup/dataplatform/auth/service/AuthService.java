package com.worldcup.dataplatform.auth.service;

import com.worldcup.dataplatform.auth.dto.AuthLoginRequest;
import com.worldcup.dataplatform.auth.dto.AuthLoginResponse;
import com.worldcup.dataplatform.auth.dto.CurrentAdminUserResponse;
import com.worldcup.dataplatform.auth.mapper.AdminAccessTokenMapper;
import com.worldcup.dataplatform.auth.mapper.AdminUserMapper;
import com.worldcup.dataplatform.auth.mapper.PermissionMapper;
import com.worldcup.dataplatform.auth.mapper.RoleMapper;
import com.worldcup.dataplatform.auth.model.AdminAccessToken;
import com.worldcup.dataplatform.auth.model.AdminUser;
import com.worldcup.dataplatform.auth.model.Permission;
import com.worldcup.dataplatform.auth.model.Role;
import com.worldcup.dataplatform.auth.security.TokenHasher;
import com.worldcup.dataplatform.common.error.BusinessException;
import com.worldcup.dataplatform.common.error.ErrorCode;
import com.worldcup.dataplatform.common.id.IdGenerator;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.List;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
public class AuthService {

    private static final int TOKEN_BYTE_LENGTH = 32;
    private static final int TOKEN_HOURS_TO_LIVE = 12;

    private final AdminUserMapper adminUserMapper;
    private final RoleMapper roleMapper;
    private final PermissionMapper permissionMapper;
    private final AdminAccessTokenMapper accessTokenMapper;
    private final PasswordEncoder passwordEncoder;
    private final IdGenerator idGenerator;
    private final TokenHasher tokenHasher;
    private final SecureRandom secureRandom = new SecureRandom();

    public AuthService(
            AdminUserMapper adminUserMapper,
            RoleMapper roleMapper,
            PermissionMapper permissionMapper,
            AdminAccessTokenMapper accessTokenMapper,
            PasswordEncoder passwordEncoder,
            IdGenerator idGenerator,
            TokenHasher tokenHasher
    ) {
        this.adminUserMapper = adminUserMapper;
        this.roleMapper = roleMapper;
        this.permissionMapper = permissionMapper;
        this.accessTokenMapper = accessTokenMapper;
        this.passwordEncoder = passwordEncoder;
        this.idGenerator = idGenerator;
        this.tokenHasher = tokenHasher;
    }

    @Transactional
    public AuthLoginResponse login(AuthLoginRequest request) {
        if (!StringUtils.hasText(request.username()) || !StringUtils.hasText(request.password())) {
            throw new BusinessException(ErrorCode.BAD_REQUEST, "username and password are required");
        }

        AdminUser user = adminUserMapper.selectByUsername(request.username().trim());
        if (user == null || !passwordEncoder.matches(request.password(), user.getPasswordHash())) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "invalid username or password");
        }
        if (!Boolean.TRUE.equals(user.getEnabled())) {
            throw new BusinessException(ErrorCode.FORBIDDEN, "user is disabled");
        }

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime expiresAt = now.plusHours(TOKEN_HOURS_TO_LIVE);
        String rawToken = generateToken();

        AdminAccessToken token = new AdminAccessToken();
        token.setId(idGenerator.nextId());
        token.setTokenHash(tokenHasher.sha256Hex(rawToken));
        token.setUserId(user.getId());
        token.setExpiresAt(expiresAt);
        token.setCreatedAt(now);
        accessTokenMapper.insert(token);
        adminUserMapper.updateLastLoginAt(user.getId(), now);

        return new AuthLoginResponse(rawToken, "Bearer", expiresAt, toCurrentUser(user));
    }

    public CurrentAdminUserResponse currentUser(String rawToken) {
        if (!StringUtils.hasText(rawToken)) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "missing access token");
        }
        AdminAccessToken token = accessTokenMapper.selectActiveByHash(tokenHasher.sha256Hex(rawToken), LocalDateTime.now());
        if (token == null) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "invalid access token");
        }
        AdminUser user = adminUserMapper.selectById(token.getUserId());
        if (user == null || !Boolean.TRUE.equals(user.getEnabled())) {
            throw new BusinessException(ErrorCode.UNAUTHORIZED, "invalid access token");
        }
        return toCurrentUser(user);
    }

    @Transactional
    public void logout(String rawToken) {
        if (StringUtils.hasText(rawToken)) {
            accessTokenMapper.revokeByHash(tokenHasher.sha256Hex(rawToken), LocalDateTime.now());
        }
    }

    private CurrentAdminUserResponse toCurrentUser(AdminUser user) {
        List<String> roles = roleMapper.selectByUserId(user.getId())
                .stream()
                .map(Role::getRoleCode)
                .toList();
        List<String> permissions = permissionMapper.selectByUserId(user.getId())
                .stream()
                .map(Permission::getPermissionCode)
                .distinct()
                .toList();
        return new CurrentAdminUserResponse(
                user.getId(),
                user.getUsername(),
                user.getDisplayName(),
                roles,
                permissions
        );
    }

    private String generateToken() {
        byte[] bytes = new byte[TOKEN_BYTE_LENGTH];
        secureRandom.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }
}
