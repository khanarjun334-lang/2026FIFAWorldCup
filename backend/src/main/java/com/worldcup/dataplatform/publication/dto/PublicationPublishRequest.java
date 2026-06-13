package com.worldcup.dataplatform.publication.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record PublicationPublishRequest(
        @NotBlank String publicationBatchId,
        @NotNull Long approvalRecordId,
        String publishNote
) {
}
