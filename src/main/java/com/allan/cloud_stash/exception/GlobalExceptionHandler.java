package com.allan.cloud_stash.exception;

import io.minio.errors.MinioException;
import jakarta.validation.ConstraintViolationException;
import java.io.IOException;
import java.net.URI;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

@RestControllerAdvice
public class GlobalExceptionHandler {

  @ExceptionHandler(FileNotFoundException.class)
  ProblemDetail handleFileNotFound(FileNotFoundException ex) {
    return problemDetail(HttpStatus.NOT_FOUND, ex.getMessage(), "file-not-found");
  }

  @ExceptionHandler({MethodArgumentNotValidException.class, ConstraintViolationException.class})
  ProblemDetail handleValidation(Exception ex) {
    return problemDetail(HttpStatus.BAD_REQUEST, ex.getMessage(), "validation-error");
  }

  @ExceptionHandler(MaxUploadSizeExceededException.class)
  ProblemDetail handleUploadTooLarge(MaxUploadSizeExceededException ex) {
    return problemDetail(HttpStatus.CONTENT_TOO_LARGE, "Uploaded file exceeds the 50MB limit", "upload-too-large");
  }

  @ExceptionHandler(StorageQuotaExceededException.class)
  ProblemDetail handleStorageQuotaExceeded(StorageQuotaExceededException ex) {
    return problemDetail(HttpStatus.INSUFFICIENT_STORAGE, ex.getMessage(), "storage-quota-exceeded");
  }

  @ExceptionHandler(IllegalStateException.class)
  ProblemDetail handleConflict(IllegalStateException ex) {
    return problemDetail(HttpStatus.CONFLICT, ex.getMessage(), "conflict");
  }

  @ExceptionHandler({MinioException.class, IOException.class})
  ProblemDetail handleStorageFailure(Exception ex) {
    return problemDetail(HttpStatus.BAD_GATEWAY, "Object storage request failed: " + ex.getMessage(), "storage-error");
  }

  @ExceptionHandler(Exception.class)
  ProblemDetail handleUnexpected(Exception ex) {
    return problemDetail(HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occurred", "internal-error");
  }

  private ProblemDetail problemDetail(HttpStatus status, String detail, String typeSuffix) {
    ProblemDetail problemDetail = ProblemDetail.forStatusAndDetail(status, detail);
    problemDetail.setType(URI.create("https://cloud-stash.internal/errors/" + typeSuffix));
    return problemDetail;
  }
}