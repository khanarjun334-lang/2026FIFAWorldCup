package com.worldcup.dataplatform.publication.dto;

public record PublicationMutationContext(
        String actor,
        String requestId,
        String traceId,
        String ipAddress,
        String userAgent
) {
}
