package com.worldcup.dataplatform.settings.dto;

import com.worldcup.dataplatform.dictionary.dto.DictionaryItemResponse;
import java.util.List;
import java.util.Map;

public record AdminSettingsOverviewResponse(
        Map<String, List<DictionaryItemResponse>> dictionaries,
        SettingsEnvironmentResponse environment,
        SettingsDefaultAdminResponse defaultAdmin,
        SettingsInternalAuthResponse internalAuth,
        SettingsAlertingResponse alerting
) {
}
