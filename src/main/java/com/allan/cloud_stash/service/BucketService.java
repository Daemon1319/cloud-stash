package com.allan.cloud_stash.service;

import com.allan.cloud_stash.config.BucketProperties;
import com.allan.cloud_stash.dto.BucketResponse;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class BucketService {

  private final BucketProperties bucketProperties;

  public BucketService(BucketProperties bucketProperties) {
    this.bucketProperties = bucketProperties;
  }

  public List<BucketResponse> listBuckets() {
    return bucketProperties.buckets().stream()
        .map(BucketResponse::new)
        .toList();
  }
}