package com.allan.cloud_stash.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

/**
 * Metadata record for a file stored in MinIO. The actual bytes live in
 * MinIO; this row is what lets the app answer "what files exist" without
 * a round trip to the object store for every list/detail view.
 *
 * Uses GenerationType.UUID (native to Hibernate 6+/Jakarta Persistence 3.1,
 * bundled with Spring Boot 4) instead of the old @GenericGenerator("uuid2")
 * pattern, which is deprecated.
 */
@Entity
@Table(name = "file_metadata")
public class FileMetadata {

  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  private UUID id;

  @Column(nullable = false)
  private String originalFileName;

  @Column(nullable = false, unique = true)
  private String storedFileName;

  @Column(nullable = false)
  private String contentType;

  @Column(nullable = false)
  private Long fileSize;

  @Column(nullable = false)
  private String bucketName;

  @Column(nullable = false)
  private Instant uploadedAt;

  protected FileMetadata() {
    // required by JPA
  }

  public FileMetadata(
      String originalFileName,
      String storedFileName,
      String contentType,
      Long fileSize,
      String bucketName,
      Instant uploadedAt
  ) {
    this.originalFileName = originalFileName;
    this.storedFileName = storedFileName;
    this.contentType = contentType;
    this.fileSize = fileSize;
    this.bucketName = bucketName;
    this.uploadedAt = uploadedAt;
  }

  public UUID getId() {
    return id;
  }

  public String getOriginalFileName() {
    return originalFileName;
  }

  public String getStoredFileName() {
    return storedFileName;
  }

  public String getContentType() {
    return contentType;
  }

  public Long getFileSize() {
    return fileSize;
  }

  public String getBucketName() {
    return bucketName;
  }

  public Instant getUploadedAt() {
    return uploadedAt;
  }
}