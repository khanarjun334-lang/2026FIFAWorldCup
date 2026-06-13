package com.worldcup.dataplatform.review.dto;

import com.worldcup.dataplatform.review.model.ReviewTask;
import java.time.LocalDateTime;

public record ReviewTaskResponse(
        Long id,
        Long factId,
        String assignedTo,
        String status,
        String decision,
        String decisionNote,
        LocalDateTime createdAt,
        LocalDateTime updatedAt,
        LocalDateTime resolvedAt
) {

    public static ReviewTaskResponse from(ReviewTask task) {
        return new ReviewTaskResponse(
                task.getId(),
                task.getFactId(),
                task.getAssignedTo(),
                task.getStatus(),
                task.getDecision(),
                task.getDecisionNote(),
                task.getCreatedAt(),
                task.getUpdatedAt(),
                task.getResolvedAt()
        );
    }
}
