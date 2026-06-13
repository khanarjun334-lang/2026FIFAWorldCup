package com.worldcup.dataplatform.review.dto;

import jakarta.validation.constraints.NotNull;

public record ReviewTaskCreateRequest(
        @NotNull Long factId,
        String assignedTo
) {
}
