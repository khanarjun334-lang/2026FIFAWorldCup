package com.worldcup.dataplatform.publication.dto;

import jakarta.validation.constraints.NotNull;

public record PublicationRollbackRequest(
        @NotNull Long approvalRecordId,
        String reason
) {
}
