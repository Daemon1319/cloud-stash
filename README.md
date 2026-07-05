# CloudStash

A cloud-native file storage REST API built with **Spring Boot 4** and **MinIO** (S3-compatible). Handles file uploads, metadata tracking, and secure time-limited download links via presigned URLs.

## Key Features

- **S3-Compatible Storage** — Streams files directly to MinIO, no intermediate disk writes
- **Presigned Download URLs** — Time-limited, server-generated download links (no client credentials needed)
- **File Metadata Tracking** — Original filename, content type, size, and upload timestamp persisted in PostgreSQL
- **Multi-Bucket Support** — Organize files across multiple logical storage buckets

## Tech Stack

Java 21 · Spring Boot 4 · MinIO 9.0 · OkHttp 5 · PostgreSQL · Spring Data JPA

## API Endpoints

| Method | Endpoint                        | Description                          |
|--------|---------------------------------|--------------------------------------|
| POST   | `/api/files/upload`             | Upload a file to a bucket            |
| GET    | `/api/files?bucketName=`        | List all files in a bucket           |
| GET    | `/api/files/{id}/presigned-url` | Generate a time-limited download URL |
| DELETE | `/api/files/{id}`               | Delete file and its metadata         |
| GET    | `/api/buckets`                  | List available storage buckets       |

