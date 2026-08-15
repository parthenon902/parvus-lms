package com.parvus.lms.service;

import io.minio.GetPresignedObjectUrlArgs;
import io.minio.MinioClient;
import io.minio.PutObjectArgs;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FileStorageServiceTest {

    @Mock
    private MinioClient minioClient;

    @InjectMocks
    private FileStorageService fileStorageService;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(fileStorageService, "bucketName", "test-bucket");
    }

    @Test
    @DisplayName("uploadFile: Загружает файл в MinIO и возвращает правильный objectKey")
    void uploadFile_ShouldUploadFileAndReturnObjectKey() throws Exception {
        // --- GIVEN ---
        MockMultipartFile file = new MockMultipartFile(
                "file",
                "lecture.pdf",
                "application/pdf",
                "Test content".getBytes()
        );

        // --- WHEN ---
        String objectKey = fileStorageService.uploadFile(file, "materials");

        // --- THEN ---
        assertThat(objectKey).startsWith("materials/").endsWith(".pdf");
        verify(minioClient).putObject(any(PutObjectArgs.class));
    }

    @Test
    @DisplayName("generatePresignedDownloadUrl: Генерирует временную ссылку на скачивание")
    void generatePresignedDownloadUrl_ShouldReturnUrl() throws Exception {
        // --- GIVEN ---
        String objectKey = "materials/test.pdf";
        String expectedUrl = "http://localhost:9000/test-bucket/materials/test.pdf?token=123";

        when(minioClient.getPresignedObjectUrl(any(GetPresignedObjectUrlArgs.class)))
                .thenReturn(expectedUrl);

        // --- WHEN ---
        String actualUrl = fileStorageService.generatePresignedDownloadUrl(objectKey);

        // --- THEN ---
        assertThat(actualUrl).isEqualTo(expectedUrl);
        verify(minioClient).getPresignedObjectUrl(any(GetPresignedObjectUrlArgs.class));
    }
}
