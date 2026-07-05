package com.allan.cloud_stash.dto;

import java.time.Instant;

public record PresignedUrlResponse(
    String url,
    Instant expiresAt
) {
}