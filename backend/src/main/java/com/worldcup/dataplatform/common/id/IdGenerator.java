package com.worldcup.dataplatform.common.id;

import java.util.concurrent.atomic.AtomicInteger;
import org.springframework.stereotype.Component;

@Component
public class IdGenerator {

    private static final int COUNTER_LIMIT = 10_000;

    private final AtomicInteger counter = new AtomicInteger();

    public long nextId() {
        int sequence = counter.updateAndGet(value -> (value + 1) % COUNTER_LIMIT);
        return System.currentTimeMillis() * COUNTER_LIMIT + sequence;
    }
}
