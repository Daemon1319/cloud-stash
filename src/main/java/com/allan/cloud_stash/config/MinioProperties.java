package com.allan.cloud_stash.config;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "cloud-stash.minio")
public record MinioProperties(

    @NotBlank
    String endpoint,

    @NotBlank
    String accessKey,

    @NotBlank
    String secretKey,

    @Positive
    long presignedUrlExpirySeconds
) {
}