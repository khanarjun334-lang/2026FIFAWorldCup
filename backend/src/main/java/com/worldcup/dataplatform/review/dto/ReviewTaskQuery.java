package com.worldcup.dataplatform.review.dto;

public record ReviewTaskQuery(
        Long factId,
        String assignedTo,
        String status,
        String decision,
        Integer page,
        Integer pageSize
) {
}
