package com.allan.cloud_stash.service;

import com.allan.cloud_stash.config.MinioProperties;
import com.allan.cloud_stash.config.StorageQuotaProperties;
import com.allan.cloud_stash.dto.FileMetadataResponse;
import com.allan.cloud_stash.dto.PresignedUrlResponse;
import com.allan.cloud_stash.entity.FileMetadata;
import com.allan.cloud_stash.exception.FileNotFoundException;
import com.allan.cloud_stash.exception.StorageQuotaExceededException;
import com.allan.cloud_stash.repository.FileMetadataRepository;
import io.minio.GetPresignedObjectUrlArgs;
import io.minio.Http;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectArgs;
import io.minio.errors.MinioException;
import java.io.IOException;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class FileService {

  private final MinioClient minioClient;
  private final MinioProperties minioProperties;
  private final StorageQuotaProperties storageQuotaProperties;
  private final FileMetadataRepository fileMetadataRepository;

  public FileService(
      MinioClient minioClient,
      MinioProperties minioProperties,
      StorageQuotaProperties storageQuotaProperties,
      FileMetadataRepository fileMetadataRepository
  ) {
    this.minioClient = minioClient;
    this.minioProperties = minioProperties;
    this.storageQuotaProperties = storageQuotaProperties;
    this.fileMetadataRepository = fileMetadataRepository;
  }

  public FileMetadataResponse uploadFile(MultipartFile file, String bucketName) throws MinioException, IOException {
    enforceStorageQuota(file.getSize());

    String storedFileName = UUID.randomUUID() + extensionOf(file.getOriginalFilename());
    String contentType = file.getContentType() != null ? file.getContentType() : "application/octet-stream";

    try (var inputStream = file.getInputStream()) {
      minioClient.putObject(
          PutObjectArgs.builder()
              .bucket(bucketName)
              .object(storedFileName)
              .stream(inputStream, file.getSize(), -1L)
              .contentType(contentType)
              .build()
      );
    }

    FileMetadata saved = fileMetadataRepository.save(new FileMetadata(
        file.getOriginalFilename(),
        storedFileName,
        contentType,
        file.getSize(),
        bucketName,
        Instant.now()
    ));

    return toResponse(saved);
  }

  public List<FileMetadataResponse> listFiles(String bucketName) {
    return fileMetadataRepository.findByBucketName(bucketName).stream()
        .map(this::toResponse)
        .toList();
  }

  public PresignedUrlResponse generatePresignedUrl(UUID fileId) throws MinioException {
    FileMetadata metadata = fileMetadataRepository.findById(fileId)
        .orElseThrow(() -> new FileNotFoundException(fileId));

    long expirySeconds = minioProperties.presignedUrlExpirySeconds();

    String url = minioClient.getPresignedObjectUrl(
        GetPresignedObjectUrlArgs.builder()
            .method(Http.Method.GET)
            .bucket(metadata.getBucketName())
            .object(metadata.getStoredFileName())
            .expiry((int) expirySeconds)
            .build()
    );

    return new PresignedUrlResponse(url, Instant.now().plusSeconds(expirySeconds));
  }

  public void deleteFile(UUID fileId) throws MinioException {
    FileMetadata metadata = fileMetadataRepository.findById(fileId)
        .orElseThrow(() -> new FileNotFoundException(fileId));

    minioClient.removeObject(
        RemoveObjectArgs.builder()
            .bucket(metadata.getBucketName())
            .object(metadata.getStoredFileName())
            .build()
    );

    fileMetadataRepository.delete(metadata);
  }

  private void enforceStorageQuota(long incomingBytes) {
    long currentTotalBytes = fileMetadataRepository.sumTotalFileSize();
    long maxTotalBytes = storageQuotaProperties.maxTotalBytes();

    if (currentTotalBytes + incomingBytes > maxTotalBytes) {
      throw new StorageQuotaExceededException(currentTotalBytes, incomingBytes, maxTotalBytes);
    }
  }

  private FileMetadataResponse toResponse(FileMetadata metadata) {
    return new FileMetadataResponse(
        metadata.getId(),
        metadata.getOriginalFileName(),
        metadata.getContentType(),
        metadata.getFileSize(),
        metadata.getBucketName(),
        metadata.getUploadedAt()
    );
  }

  private String extensionOf(String originalFileName) {
    if (originalFileName == null) {
      return "";
    }
    int lastDot = originalFileName.lastIndexOf('.');
    return lastDot >= 0 ? originalFileName.substring(lastDot) : "";
  }
}