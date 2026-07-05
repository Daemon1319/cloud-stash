package com.allan.cloud_stash.repository;

import com.allan.cloud_stash.entity.FileMetadata;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface FileMetadataRepository extends JpaRepository<FileMetadata, UUID> {

  List<FileMetadata> findByBucketName(String bucketName);
  @Query("select coalesce(sum(f.fileSize), 0) from FileMetadata f")
  long sumTotalFileSize();
}