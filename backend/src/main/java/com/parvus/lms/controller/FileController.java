package com.parvus.lms.controller;

import com.parvus.lms.service.FileStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.InputStreamResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.Map;

@RestController
@RequestMapping("/api/files")
@RequiredArgsConstructor
public class FileController {

    private final FileStorageService fileStorageService;

    @PostMapping("/upload")
    public ResponseEntity<Map<String, String>> uploadFile(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "folder", defaultValue = "general") String folder) {

        String objectKey = fileStorageService.uploadFile(file, folder);
        String presignedDownloadUrl = fileStorageService.generatePresignedDownloadUrl(objectKey);

        return ResponseEntity.ok(Map.of(
                "objectKey", objectKey,
                "downloadUrl", presignedDownloadUrl
        ));
    }

    @GetMapping("/download")
    public ResponseEntity<Resource> downloadFile(@RequestParam("objectKey") String objectKey) {
        InputStream stream = fileStorageService.getFileStream(objectKey);
        String filename = objectKey.contains("/") ? objectKey.substring(objectKey.lastIndexOf('/') + 1) : objectKey;

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + filename + "\"")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(new InputStreamResource(stream));
    }

    @GetMapping("/download-url")
    public ResponseEntity<Map<String, String>> getPresignedDownloadUrl(
            @RequestParam("objectKey") String objectKey) {

        String downloadUrl = fileStorageService.generatePresignedDownloadUrl(objectKey);
        return ResponseEntity.ok(Map.of("downloadUrl", downloadUrl));
    }
}
