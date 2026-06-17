package com.worldcup.dataplatform.settings.dto;

public record SettingsInternalAuthResponse(
        boolean tokenConfigured,
        boolean signatureSecretConfigured,
        long timestampSkewSeconds
) {
}
