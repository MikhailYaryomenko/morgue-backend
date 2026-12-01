package com.shade.morgue.deceased.dto;

import java.time.Instant;
import java.util.UUID;

public record DeceasedResponse(
        UUID id,
        String deceasedId,
        boolean deletionRequested,
        Instant createdAt,
        Instant lastModifiedAt
) {}
