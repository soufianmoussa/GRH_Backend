package com.example.sirh.modules.documents.service;
import com.example.sirh.modules.documents.service.impl.*;

import com.example.sirh.modules.documents.dto.StoredFileDto;
import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.modules.documents.entity.StoredFile;
import com.example.sirh.modules.documents.enums.FileCategory;
import com.example.sirh.shared.exception.ResourceNotFoundException;
import com.example.sirh.modules.documents.mapper.StoredFileMapper;
import com.example.sirh.modules.agent.repository.AgentRepository;
import com.example.sirh.modules.documents.repository.StoredFileRepository;
import com.example.sirh.modules.documents.service.MinioStorageService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProfilePictureServiceImplTest {

    @Mock
    private StoredFileRepository storedFileRepository;
    @Mock
    private AgentRepository agentRepository;
    @Mock
    private MinioStorageService minioStorageService;
    @Mock
    private StoredFileMapper storedFileMapper;

    @InjectMocks
    private ProfilePictureServiceImpl profilePictureService;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(profilePictureService, "bucketName", "test-bucket");
    }

    @Test
    void upload_Success() {
        Agent agent = new Agent();
        agent.setId(1L);
        MockMultipartFile file = new MockMultipartFile("file", "pic.png", "image/png", "content".getBytes());
        StoredFile storedFile = new StoredFile();
        StoredFileDto dto = new StoredFileDto();

        when(agentRepository.findById(1L)).thenReturn(Optional.of(agent));
        when(storedFileRepository.findByAgentIdAndFileCategory(1L, FileCategory.PROFILE_PICTURE))
                .thenReturn(Optional.empty());
        when(storedFileRepository.save(any(StoredFile.class))).thenReturn(storedFile);
        when(storedFileMapper.toDto(storedFile)).thenReturn(dto);

        StoredFileDto result = profilePictureService.upload(1L, file);

        assertNotNull(result);
        verify(minioStorageService).uploadFile(eq("test-bucket"), anyString(), eq(file));
        verify(storedFileRepository).save(any(StoredFile.class));
    }

    @Test
    void upload_AgentNotFound_ThrowsException() {
        MockMultipartFile file = new MockMultipartFile("file", "pic.png", "image/png", "content".getBytes());
        when(agentRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> profilePictureService.upload(1L, file));
    }

    @Test
    void get_Success() {
        StoredFile storedFile = new StoredFile();
        storedFile.setBucketName("test-bucket");
        storedFile.setObjectName("obj");
        StoredFileDto dto = new StoredFileDto();

        when(storedFileRepository.findByAgentIdAndFileCategory(1L, FileCategory.PROFILE_PICTURE))
                .thenReturn(Optional.of(storedFile));
        when(storedFileMapper.toDto(storedFile)).thenReturn(dto);
        when(minioStorageService.getPresignedUrl("test-bucket", "obj")).thenReturn("http://url");

        StoredFileDto result = profilePictureService.get(1L);

        assertNotNull(result);
        assertEquals("http://url", result.getUrl());
    }

    @Test
    void delete_Success() {
        StoredFile storedFile = new StoredFile();
        storedFile.setBucketName("test-bucket");
        storedFile.setObjectName("obj");

        when(storedFileRepository.findByAgentIdAndFileCategory(1L, FileCategory.PROFILE_PICTURE))
                .thenReturn(Optional.of(storedFile));

        profilePictureService.delete(1L);

        verify(minioStorageService).deleteFile("test-bucket", "obj");
        verify(storedFileRepository).delete(storedFile);
    }
}
