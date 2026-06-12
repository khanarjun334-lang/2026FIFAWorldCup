package com.worldcup.dataplatform.evidence.dto;

import jakarta.validation.constraints.NotNull;

public record EvidenceConflictRequest(@NotNull Boolean conflict) {
}
