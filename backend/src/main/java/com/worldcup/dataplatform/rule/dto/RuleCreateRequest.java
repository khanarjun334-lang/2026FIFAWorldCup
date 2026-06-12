package com.worldcup.dataplatform.rule.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record RuleCreateRequest(
        @NotBlank String ruleCode,
        @NotBlank String ruleName,
        @NotBlank String ruleType,
        @NotNull Object ruleConfig,
        Boolean enabled
) {
}
