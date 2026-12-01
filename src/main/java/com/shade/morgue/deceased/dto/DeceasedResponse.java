package com.shade.morgue.deceased.dto;

import java.util.UUID;

public record DeceasedResponse(
        UUID id,
        String deceasedId,
        boolean deletionRequested
) {}
