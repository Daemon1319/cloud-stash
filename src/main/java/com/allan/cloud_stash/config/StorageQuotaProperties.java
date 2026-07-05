package com.allan.cloud_stash.config;

import jakarta.validation.constraints.Positive;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "cloud-stash.storage")
public record StorageQuotaProperties(

    @Positive
    long maxTotalBytes
) {
}