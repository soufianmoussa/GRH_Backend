package com.example.sirh.modules.documents.service;

import org.springframework.web.multipart.MultipartFile;

public interface MinioStorageService {

    void createBucketIfNotExists(String bucketName);

    String uploadFile(String bucketName, String objectName, MultipartFile file);

    void deleteFile(String bucketName, String objectName);

    /**
     * Lit intégralement un objet en mémoire. Réservé aux traitements serveur qui ont besoin du
     * contenu binaire (analyse OCR) : le navigateur, lui, passe toujours par
     * {@link #getPresignedUrl(String, String)}.
     */
    byte[] downloadFile(String bucketName, String objectName);

    String getPresignedUrl(String bucketName, String objectName);
}
