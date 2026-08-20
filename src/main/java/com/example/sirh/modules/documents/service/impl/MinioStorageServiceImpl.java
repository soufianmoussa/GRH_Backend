package com.example.sirh.modules.documents.service.impl;

import com.example.sirh.modules.documents.service.MinioStorageService;
import io.minio.*;
import io.minio.http.Method;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
public class MinioStorageServiceImpl implements MinioStorageService {

    /** Used for all backend-to-MinIO I/O (uploads, deletes, bucket admin). */
    private final MinioClient minioClient;
    /** Used ONLY to generate presigned URLs the browser will fetch. */
    private final MinioClient presignClient;

    public MinioStorageServiceImpl(MinioClient minioClient,
                                   @Qualifier("minioPresignClient") MinioClient presignClient) {
        this.minioClient = minioClient;
        this.presignClient = presignClient;
    }

    @Override
    public void createBucketIfNotExists(String bucketName) {
        try {
            boolean exists = minioClient.bucketExists(
                    BucketExistsArgs.builder().bucket(bucketName).build()
            );
            if (!exists) {
                minioClient.makeBucket(
                        MakeBucketArgs.builder().bucket(bucketName).build()
                );
                log.info("Bucket '{}' created successfully", bucketName);
            }
        } catch (Exception e) {
            throw new RuntimeException("Error creating bucket: " + bucketName, e);
        }
    }

    @Override
    public String uploadFile(String bucketName, String objectName, MultipartFile file) {
        try (InputStream inputStream = file.getInputStream()) {
            minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(bucketName)
                            .object(objectName)
                            .stream(inputStream, file.getSize(), -1)
                            .contentType(file.getContentType())
                            .build()
            );
            log.info("File '{}' uploaded to bucket '{}'", objectName, bucketName);
            return objectName;
        } catch (Exception e) {
            throw new RuntimeException("Error uploading file: " + objectName, e);
        }
    }

    @Override
    public void deleteFile(String bucketName, String objectName) {
        try {
            minioClient.removeObject(
                    RemoveObjectArgs.builder()
                            .bucket(bucketName)
                            .object(objectName)
                            .build()
            );
            log.info("File '{}' deleted from bucket '{}'", objectName, bucketName);
        } catch (Exception e) {
            throw new RuntimeException("Error deleting file: " + objectName, e);
        }
    }

    @Override
    public byte[] downloadFile(String bucketName, String objectName) {
        try (InputStream stream = minioClient.getObject(
                GetObjectArgs.builder().bucket(bucketName).object(objectName).build())) {
            return stream.readAllBytes();
        } catch (Exception e) {
            throw new RuntimeException("Error downloading file: " + objectName, e);
        }
    }

    @Override
    public String getPresignedUrl(String bucketName, String objectName) {
        try {
            // Signed against the PUBLIC endpoint so the signature matches the
            // host header the browser will send. Using the internal client
            // here would produce SignatureDoesNotMatch in Docker setups.
            return presignClient.getPresignedObjectUrl(
                    GetPresignedObjectUrlArgs.builder()
                            .method(Method.GET)
                            .bucket(bucketName)
                            .object(objectName)
                            .expiry(1, TimeUnit.HOURS)
                            .build()
            );
        } catch (Exception e) {
            throw new RuntimeException("Error generating presigned URL for: " + objectName, e);
        }
    }
}
