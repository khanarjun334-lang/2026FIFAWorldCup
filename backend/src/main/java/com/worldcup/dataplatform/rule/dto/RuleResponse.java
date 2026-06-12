package com.worldcup.dataplatform.rule.dto;

import com.worldcup.dataplatform.rule.model.SystemRule;
import java.time.LocalDateTime;

public record RuleResponse(
        Long id,
        String ruleCode,
        String ruleName,
        String ruleType,
        Object ruleConfig,
        Integer version,
        Boolean enabled,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {

    public static RuleResponse from(SystemRule rule, Object ruleConfig) {
        return new RuleResponse(
                rule.getId(),
                rule.getRuleCode(),
                rule.getRuleName(),
                rule.getRuleType(),
                ruleConfig,
                rule.getVersion(),
                rule.getEnabled(),
                rule.getCreatedAt(),
                rule.getUpdatedAt()
        );
    }
}
