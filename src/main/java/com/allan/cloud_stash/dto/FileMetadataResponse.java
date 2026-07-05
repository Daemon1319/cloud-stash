package com.allan.cloud_stash.dto;

import java.time.Instant;
import java.util.UUID;

public record FileMetadataResponse(
    UUID id,
    String originalFileName,
    String contentType,
    Long fileSize,
    String bucketName,
    Instant uploadedAt
) {
}