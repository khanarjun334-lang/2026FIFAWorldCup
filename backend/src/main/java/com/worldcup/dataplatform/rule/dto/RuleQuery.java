package com.worldcup.dataplatform.rule.dto;

public record RuleQuery(
        String ruleType,
        Boolean enabled,
        String keyword,
        Integer page,
        Integer pageSize
) {
}
