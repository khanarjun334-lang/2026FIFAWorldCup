package com.worldcup.dataplatform.evidence.dto;

public record EvidenceQuery(
        Long factId,
        Long sourceId,
        Boolean conflict,
        String keyword,
        Integer page,
        Integer pageSize
) {
}
