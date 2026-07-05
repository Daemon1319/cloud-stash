package com.allan.cloud_stash.controller;

import com.allan.cloud_stash.dto.FileMetadataResponse;
import com.allan.cloud_stash.dto.PresignedUrlResponse;
import com.allan.cloud_stash.dto.UploadResponse;
import com.allan.cloud_stash.service.FileService;
import io.minio.errors.MinioException;
import java.io.IOException;
import java.net.URI;
import java.util.List;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/files")
public class FileController {

  private final FileService fileService;

  public FileController(FileService fileService) {
    this.fileService = fileService;
  }

  @PostMapping("/upload")
  ResponseEntity<UploadResponse> uploadFile(
      @RequestParam MultipartFile file,
      @RequestParam String bucketName
  ) throws MinioException, IOException {
    FileMetadataResponse metadata = fileService.uploadFile(file, bucketName);
    return ResponseEntity
        .created(URI.create("/api/files/" + metadata.id()))
        .body(new UploadResponse(metadata));
  }

  @GetMapping
  List<FileMetadataResponse> listFiles(@RequestParam String bucketName) {
    return fileService.listFiles(bucketName);
  }

  @GetMapping("/{id}/presigned-url")
  PresignedUrlResponse getPresignedUrl(@PathVariable UUID id) throws MinioException {
    return fileService.generatePresignedUrl(id);
  }

  @DeleteMapping("/{id}")
  ResponseEntity<Void> deleteFile(@PathVariable UUID id) throws MinioException {
    fileService.deleteFile(id);
    return ResponseEntity.noContent().build();
  }
}