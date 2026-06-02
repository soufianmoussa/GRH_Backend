package com.example.sirh.modules.documents.service;
import com.example.sirh.modules.documents.service.impl.*;

import io.minio.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MinioStorageServiceImplTest {

    @Mock
    private MinioClient minioClient;

    @Mock
    private MinioClient minioPresignClient;

    private MinioStorageServiceImpl minioStorageService;

    @BeforeEach
    void setUp() {
        minioStorageService = new MinioStorageServiceImpl(minioClient, minioPresignClient);
    }

    @Test
    void createBucketIfNotExists_CreatesBucket() throws Exception {
        when(minioClient.bucketExists(any(BucketExistsArgs.class))).thenReturn(false);

        minioStorageService.createBucketIfNotExists("test-bucket");

        verify(minioClient).makeBucket(any(MakeBucketArgs.class));
    }

    @Test
    void uploadFile_Success() throws Exception {
        MockMultipartFile file = new MockMultipartFile("file", "test.txt", "text/plain", "content".getBytes());

        String result = minioStorageService.uploadFile("test-bucket", "test-obj", file);

        assertEquals("test-obj", result);
        verify(minioClient).putObject(any(PutObjectArgs.class));
    }

    @Test
    void deleteFile_Success() throws Exception {
        minioStorageService.deleteFile("test-bucket", "test-obj");

        verify(minioClient).removeObject(any(RemoveObjectArgs.class));
    }

    @Test
    void getPresignedUrl_Success() throws Exception {
        when(minioPresignClient.getPresignedObjectUrl(any(GetPresignedObjectUrlArgs.class))).thenReturn("http://presigned-url");

        String result = minioStorageService.getPresignedUrl("test-bucket", "test-obj");

        assertEquals("http://presigned-url", result);
        verify(minioPresignClient).getPresignedObjectUrl(any(GetPresignedObjectUrlArgs.class));
        verifyNoInteractions(minioClient);
    }
}
