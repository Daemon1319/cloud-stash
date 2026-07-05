package com.allan.cloud_stash.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record CreateBucketRequest(

    @NotBlank
    @Pattern(
        regexp = "^[a-z0-9][a-z0-9-]{1,61}[a-z0-9]$",
        message = "Bucket name must be 3-63 characters: lowercase letters, digits, and hyphens only"
    )
    String name
) {
}