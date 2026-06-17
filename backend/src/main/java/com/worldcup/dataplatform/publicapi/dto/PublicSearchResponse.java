package com.worldcup.dataplatform.publicapi.dto;

import java.util.List;

public record PublicSearchResponse(
        List<PublicSearchResultResponse> list
) {
}
