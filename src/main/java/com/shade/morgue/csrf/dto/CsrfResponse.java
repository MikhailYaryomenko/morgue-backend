package com.shade.morgue.csrf.dto;

public record CsrfResponse(
        String headerName,
        String parameterName,
        String token
) {}
