package com.worldcup.dataplatform.settings.dto;

public record SettingsDefaultAdminResponse(
        boolean checkOnStartup,
        boolean enabled,
        String username,
        boolean fixedPasswordHashConfigured
) {
}
