package com.worldcup.dataplatform.auth.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class InternalAuthProperties {

    private final String token;
    private final String signatureSecret;
    private final long timestampSkewSeconds;

    public InternalAuthProperties(
            @Value("${app.internal-auth.token:}") String token,
            @Value("${app.internal-auth.signature-secret:}") String signatureSecret,
            @Value("${app.internal-auth.timestamp-skew-seconds:300}") long timestampSkewSeconds
    ) {
        this.token = token;
        this.signatureSecret = signatureSecret;
        this.timestampSkewSeconds = timestampSkewSeconds;
    }

    public String token() {
        return token;
    }

    public String signatureSecret() {
        return signatureSecret;
    }

    public long timestampSkewSeconds() {
        return timestampSkewSeconds;
    }
}
