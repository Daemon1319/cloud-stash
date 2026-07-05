package com.allan.cloud_stash.exception;

public class StorageQuotaExceededException extends RuntimeException {

  public StorageQuotaExceededException(long currentTotalBytes, long incomingBytes, long maxTotalBytes) {
    super(
        "Storage quota exceeded: uploading this file would bring usage to %s, over the %s limit (currently at %s)"
            .formatted(
                humanReadable(currentTotalBytes + incomingBytes),
                humanReadable(maxTotalBytes),
                humanReadable(currentTotalBytes)));
  }

  private static String humanReadable(long bytes) {
    if (bytes >= 1_073_741_824L)
      return "%.2f GB".formatted(bytes / 1_073_741_824.0);
    if (bytes >= 1_048_576L)
      return "%.2f MB".formatted(bytes / 1_048_576.0);
    if (bytes >= 1_024L)
      return "%.2f KB".formatted(bytes / 1_024.0);
    return bytes + " B";
  }
}