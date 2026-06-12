package com.worldcup.dataplatform.fact.dto;

public record FactStateUpdateRequest(
        String reviewState,
        String publishState,
        String summary
) {
}
