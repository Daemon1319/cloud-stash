package com.allan.cloud_stash.config;

import jakarta.validation.constraints.NotEmpty;
import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "cloud-stash")
public record BucketProperties(

    @NotEmpty
    List<String> buckets
) {
}