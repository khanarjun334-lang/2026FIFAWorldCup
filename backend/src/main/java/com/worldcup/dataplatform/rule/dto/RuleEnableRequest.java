package com.worldcup.dataplatform.rule.dto;

import jakarta.validation.constraints.NotNull;

public record RuleEnableRequest(@NotNull Boolean enabled) {
}
