package com.worldcup.dataplatform.auth.security;

import java.time.Instant;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class InternalNonceStore {

    private final Map<String, Long> nonceExpirations = new HashMap<>();

    public synchronized boolean markIfUnused(String nonce, long ttlSeconds) {
        long now = Instant.now().getEpochSecond();
        purgeExpired(now);
        if (nonceExpirations.containsKey(nonce)) {
            return false;
        }
        nonceExpirations.put(nonce, now + ttlSeconds);
        return true;
    }

    private void purgeExpired(long now) {
        Iterator<Map.Entry<String, Long>> iterator = nonceExpirations.entrySet().iterator();
        while (iterator.hasNext()) {
            if (iterator.next().getValue() < now) {
                iterator.remove();
            }
        }
    }
}
