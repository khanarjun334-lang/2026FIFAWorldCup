package com.worldcup.dataplatform.publication.dto;

public record PublicationQuery(
        Long factId,
        String publishStatus,
        String publicationBatchId,
        String publishedBy,
        Integer page,
        Integer pageSize
) {
}
