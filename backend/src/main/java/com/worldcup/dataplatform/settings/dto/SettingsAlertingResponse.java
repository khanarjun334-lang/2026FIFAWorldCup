package com.worldcup.dataplatform.settings.dto;

import java.util.List;

public record SettingsAlertingResponse(
        boolean configured,
        String status,
        List<String> channels
) {
}
