package com.worldcup.dataplatform.publication.dto;

public record PublicationPublishResponse(
        PublicationRecordResponse record,
        PublicationSnapshotResponse snapshot
) {
}
