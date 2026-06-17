package com.worldcup.dataplatform.settings.service;

import com.worldcup.dataplatform.auth.config.DefaultAdminProperties;
import com.worldcup.dataplatform.auth.security.InternalAuthProperties;
import com.worldcup.dataplatform.dictionary.service.DictionaryService;
import com.worldcup.dataplatform.settings.dto.AdminSettingsOverviewResponse;
import com.worldcup.dataplatform.settings.dto.SettingsAlertingResponse;
import com.worldcup.dataplatform.settings.dto.SettingsDefaultAdminResponse;
import com.worldcup.dataplatform.settings.dto.SettingsEnvironmentResponse;
import com.worldcup.dataplatform.settings.dto.SettingsInternalAuthResponse;
import java.util.Arrays;
import java.util.List;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class AdminSettingsService {

    private final DictionaryService dictionaryService;
    private final Environment environment;
    private final DefaultAdminProperties defaultAdminProperties;
    private final InternalAuthProperties internalAuthProperties;

    public AdminSettingsService(
            DictionaryService dictionaryService,
            Environment environment,
            DefaultAdminProperties defaultAdminProperties,
            InternalAuthProperties internalAuthProperties
    ) {
        this.dictionaryService = dictionaryService;
        this.environment = environment;
        this.defaultAdminProperties = defaultAdminProperties;
        this.internalAuthProperties = internalAuthProperties;
    }

    public AdminSettingsOverviewResponse overview() {
        return new AdminSettingsOverviewResponse(
                dictionaryService.findAllEnabledGrouped(),
                environmentResponse(),
                defaultAdminResponse(),
                internalAuthResponse(),
                new SettingsAlertingResponse(false, "NOT_CONFIGURED", List.of())
        );
    }

    private SettingsEnvironmentResponse environmentResponse() {
        String applicationName = environment.getProperty("spring.application.name", "world-cup-data-platform");
        return new SettingsEnvironmentResponse(
                applicationName,
                Arrays.stream(environment.getActiveProfiles()).toList()
        );
    }

    private SettingsDefaultAdminResponse defaultAdminResponse() {
        return new SettingsDefaultAdminResponse(
                defaultAdminProperties.isCheckOnStartup(),
                defaultAdminProperties.isEnabled(),
                defaultAdminProperties.getUsername(),
                StringUtils.hasText(defaultAdminProperties.getFixedPasswordHash())
        );
    }

    private SettingsInternalAuthResponse internalAuthResponse() {
        return new SettingsInternalAuthResponse(
                StringUtils.hasText(internalAuthProperties.token()),
                StringUtils.hasText(internalAuthProperties.signatureSecret()),
                internalAuthProperties.timestampSkewSeconds()
        );
    }
}
