package com.worldcup.dataplatform.settings.dto;

import java.util.List;

public record SettingsEnvironmentResponse(
        String applicationName,
        List<String> activeProfiles
) {
}
