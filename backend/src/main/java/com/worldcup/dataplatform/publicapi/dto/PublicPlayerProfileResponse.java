package com.worldcup.dataplatform.publicapi.dto;

public record PublicPlayerProfileResponse(
        String avatarUrl,
        String birthDate,
        Integer heightCm,
        String preferredFoot,
        Integer jerseyNumber,
        boolean empty
) {

    public static PublicPlayerProfileResponse emptyState() {
        return new PublicPlayerProfileResponse(null, null, null, null, null, true);
    }
}
