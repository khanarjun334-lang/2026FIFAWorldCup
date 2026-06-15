package com.worldcup.dataplatform.auth.service;

import com.worldcup.dataplatform.auth.config.DefaultAdminProperties;
import com.worldcup.dataplatform.auth.mapper.AdminUserMapper;
import com.worldcup.dataplatform.auth.model.AdminUser;
import java.time.LocalDateTime;
import java.util.Set;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DefaultAdminPolicy {

    private static final Set<String> DEVELOPMENT_PROFILES = Set.of("local", "dev", "test");

    private final AdminUserMapper adminUserMapper;
    private final DefaultAdminProperties properties;
    private final Environment environment;

    public DefaultAdminPolicy(
            AdminUserMapper adminUserMapper,
            DefaultAdminProperties properties,
            Environment environment
    ) {
        this.adminUserMapper = adminUserMapper;
        this.properties = properties;
        this.environment = environment;
    }

    @Transactional
    public void enforceStartupPolicy() {
        AdminUser defaultAdmin = adminUserMapper.selectByUsername(properties.getUsername());
        if (defaultAdmin == null) {
            return;
        }

        if (!properties.isEnabled()) {
            adminUserMapper.disableByUsername(properties.getUsername(), LocalDateTime.now());
            return;
        }

        if (!Boolean.TRUE.equals(defaultAdmin.getEnabled()) || !hasFixedPassword(defaultAdmin)) {
            return;
        }

        if (isDevelopmentProfile()) {
            return;
        }

        throw new IllegalStateException(
                "fixed default admin is enabled outside local/dev/test; set DEFAULT_ADMIN_ENABLED=false "
                        + "or rotate the admin password before starting this environment"
        );
    }

    private boolean hasFixedPassword(AdminUser defaultAdmin) {
        return properties.getFixedPasswordHash().equals(defaultAdmin.getPasswordHash());
    }

    private boolean isDevelopmentProfile() {
        for (String profile : environment.getActiveProfiles()) {
            if (DEVELOPMENT_PROFILES.contains(profile)) {
                return true;
            }
        }
        return false;
    }
}
