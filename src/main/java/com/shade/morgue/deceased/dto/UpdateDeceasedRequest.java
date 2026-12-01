package com.shade.morgue.deceased.dto;

public record UpdateDeceasedRequest(
        String deceasedId,
        Boolean deletionRequested
) {}
