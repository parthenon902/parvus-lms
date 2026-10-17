package com.parvus.lms.service;

import io.minio.BucketExistsArgs;
import io.minio.GetObjectArgs;
import io.minio.GetPresignedObjectUrlArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import io.minio.RemoveObjectArgs;
import io.minio.http.Method;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class FileStorageService {

    private final MinioClient minioClient;

    @Value("${minio.bucket-name}")
    private String bucketName;

    @PostConstruct
    public void initBucket() {
        try {
            boolean found = minioClient.bucketExists(BucketExistsArgs.builder().bucket(bucketName).build());
            if (!found) {
                minioClient.makeBucket(MakeBucketArgs.builder().bucket(bucketName).build());
                log.info("S3 Bucket '{}' successfully created in MinIO.", bucketName);
            } else {
                log.info("S3 Bucket '{}' already exists in MinIO.", bucketName);
            }
        } catch (Exception e) {
            log.error("Error initializing MinIO bucket '{}': {}", bucketName, e.getMessage(), e);
        }
    }

    /**
     * Прямая загрузка файла через Spring Boot бэкенд в MinIO.
     * @return objectKey (уникальный путь к файлу в бакете)
     */
    public String uploadFile(MultipartFile file, String folder) {
        try {
            String originalFilename = file.getOriginalFilename();
            String extension = "";
            if (originalFilename != null && originalFilename.contains(".")) {
                extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }

            String objectKey = folder + "/" + UUID.randomUUID() + extension;

            try (InputStream inputStream = file.getInputStream()) {
                minioClient.putObject(
                        PutObjectArgs.builder()
                                .bucket(bucketName)
                                .object(objectKey)
                                .stream(inputStream, file.getSize(), -1)
                                .contentType(file.getContentType())
                                .build()
                );
            }

            log.info("File successfully uploaded to MinIO with key: {}", objectKey);
            return objectKey;
        } catch (Exception e) {
            log.error("Failed to upload file to MinIO: {}", e.getMessage(), e);
            throw new RuntimeException("Помилка завантаження файлу в MinIO", e);
        }
    }

    /**
     * Отримання потоку байтів файлу (InputStream) з MinIO для стримінгу через бэкенд.
     */
    public InputStream getFileStream(String objectKey) {
        try {
            return minioClient.getObject(
                    GetObjectArgs.builder()
                            .bucket(bucketName)
                            .object(objectKey)
                            .build()
            );
        } catch (Exception e) {
            log.error("Failed to get file stream from MinIO for key '{}': {}", objectKey, e.getMessage(), e);
            throw new RuntimeException("Помилка отримання файлу з MinIO", e);
        }
    }

    /**
     * Генерация временной безопасной ссылки (Presigned URL) для СКАЧИВАНИЯ файла клиентом напрямую.
     * Ссылка живет 15 минут.
     */
    public String generatePresignedDownloadUrl(String objectKey) {
        try {
            String url = minioClient.getPresignedObjectUrl(
                    GetPresignedObjectUrlArgs.builder()
                            .method(Method.GET)
                            .bucket(bucketName)
                            .object(objectKey)
                            .expiry(15, TimeUnit.MINUTES)
                            .build()
            );
            return url.replace("http://minio:9000", "http://localhost:9000");
        } catch (Exception e) {
            log.error("Failed to generate presigned download URL for key '{}': {}", objectKey, e.getMessage(), e);
            throw new RuntimeException("Помилка генерації посилання на скачування", e);
        }
    }

    /**
     * Генерация временной безопасной ссылки (Presigned URL) для ЗАГРУЗКИ файла клиентом напрямую в MinIO.
     * Ссылка живет 15 минут.
     */
    public String generatePresignedUploadUrl(String objectKey) {
        try {
            String url = minioClient.getPresignedObjectUrl(
                    GetPresignedObjectUrlArgs.builder()
                            .method(Method.PUT)
                            .bucket(bucketName)
                            .object(objectKey)
                            .expiry(15, TimeUnit.MINUTES)
                            .build()
            );
            return url.replace("http://minio:9000", "http://localhost:9000");
        } catch (Exception e) {
            log.error("Failed to generate presigned upload URL for key '{}': {}", objectKey, e.getMessage(), e);
            throw new RuntimeException("Помилка генерації посилання на завантаження", e);
        }
    }

    /**
     * Удаление файла из MinIO.
     */
    public void deleteFile(String objectKey) {
        try {
            minioClient.removeObject(
                    RemoveObjectArgs.builder()
                            .bucket(bucketName)
                            .object(objectKey)
                            .build()
            );
            log.info("File with key '{}' successfully deleted from MinIO.", objectKey);
        } catch (Exception e) {
            log.error("Failed to delete file with key '{}' from MinIO: {}", objectKey, e.getMessage(), e);
            throw new RuntimeException("Помилка видалення файлу з MinIO", e);
        }
    }
}
