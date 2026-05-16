package com.example.sirh.modules.documents.service;

import org.springframework.web.multipart.MultipartFile;

public interface MinioStorageService {

    void createBucketIfNotExists(String bucketName);

    String uploadFile(String bucketName, String objectName, MultipartFile file);

    void deleteFile(String bucketName, String objectName);

    String getPresignedUrl(String bucketName, String objectName);
}
