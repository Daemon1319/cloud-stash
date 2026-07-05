package com.allan.cloud_stash.controller;

import com.allan.cloud_stash.dto.BucketResponse;
import com.allan.cloud_stash.service.BucketService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/buckets")
public class BucketController {

  private final BucketService bucketService;

  public BucketController(BucketService bucketService) {
    this.bucketService = bucketService;
  }

  @GetMapping
  List<BucketResponse> listBuckets() {
    return bucketService.listBuckets();
  }
}