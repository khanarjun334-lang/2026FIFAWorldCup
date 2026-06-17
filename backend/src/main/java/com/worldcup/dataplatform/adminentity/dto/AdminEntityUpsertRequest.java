package com.worldcup.dataplatform.adminentity.dto;

import java.math.BigDecimal;
import java.util.Map;

public record AdminEntityUpsertRequest(
        String entityId,
        Map<String, Object> fields,
        String sourceHash,
        BigDecimal confidence,
        String summary
) {
}
