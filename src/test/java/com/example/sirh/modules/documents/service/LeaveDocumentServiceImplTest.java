package com.example.sirh.modules.documents.service;
import com.example.sirh.modules.documents.service.impl.*;

import com.example.sirh.modules.documents.dto.StoredFileDto;
import com.example.sirh.modules.leave.entity.DemandeCongeEntity;
import com.example.sirh.modules.documents.entity.StoredFile;
import com.example.sirh.modules.documents.enums.FileCategory;
import com.example.sirh.modules.leave.enums.LeaveStatus;
import com.example.sirh.shared.exception.BadRequestException;
import com.example.sirh.shared.exception.ResourceNotFoundException;
import com.example.sirh.modules.documents.mapper.StoredFileMapper;
import com.example.sirh.modules.leave.repository.DemandeCongeRepository;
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

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LeaveDocumentServiceImplTest {

    @Mock
    private StoredFileRepository storedFileRepository;
    @Mock
    private DemandeCongeRepository demandeCongeRepository;
    @Mock
    private MinioStorageService minioStorageService;
    @Mock
    private StoredFileMapper storedFileMapper;
    @Mock
    private com.example.sirh.modules.documents.ocr.StoredFileVerifier verifier;

    @InjectMocks
    private LeaveDocumentServiceImpl leaveDocumentService;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(leaveDocumentService, "bucketName", "test-bucket");
        // La verification OCR est un enrichissement : elle renvoie le fichier tel quel.
        lenient().when(verifier.verifyAndStore(any(), any(), any()))
                .thenAnswer(invocation -> invocation.getArgument(0));
        lenient().when(verifier.readChecks(any())).thenReturn(List.of());
    }

    @Test
    void upload_Success() {
        DemandeCongeEntity demande = new DemandeCongeEntity();
        demande.setId(1L);
        demande.setStatut(LeaveStatus.EN_ATTENTE);
        MockMultipartFile file = new MockMultipartFile("file", "doc.pdf", "application/pdf", "content".getBytes());
        StoredFile storedFile = new StoredFile();
        StoredFileDto dto = new StoredFileDto();

        when(demandeCongeRepository.findById(1L)).thenReturn(Optional.of(demande));
        when(storedFileRepository.save(any(StoredFile.class))).thenReturn(storedFile);
        when(storedFileMapper.toDto(storedFile)).thenReturn(dto);

        StoredFileDto result = leaveDocumentService.upload(1L, FileCategory.MEDICAL_CERTIFICATE, file);

        assertNotNull(result);
        verify(minioStorageService).uploadFile(eq("test-bucket"), anyString(), eq(file));
        verify(storedFileRepository).save(any(StoredFile.class));
    }

    @Test
    void upload_InvalidStatus_ThrowsException() {
        DemandeCongeEntity demande = new DemandeCongeEntity();
        demande.setId(1L);
        demande.setStatut(LeaveStatus.REJETEE);
        MockMultipartFile file = new MockMultipartFile("file", "doc.pdf", "application/pdf", "content".getBytes());

        when(demandeCongeRepository.findById(1L)).thenReturn(Optional.of(demande));

        assertThrows(BadRequestException.class, () -> leaveDocumentService.upload(1L, FileCategory.MEDICAL_CERTIFICATE, file));
    }

    @Test
    void getByDemande_Success() {
        StoredFile file = new StoredFile();
        file.setBucketName("test-bucket");
        file.setObjectName("obj");
        StoredFileDto dto = new StoredFileDto();

        when(storedFileRepository.findByDemandeCongeId(1L)).thenReturn(List.of(file));
        when(storedFileMapper.toDto(file)).thenReturn(dto);
        when(minioStorageService.getPresignedUrl("test-bucket", "obj")).thenReturn("http://url");

        List<StoredFileDto> result = leaveDocumentService.getByDemande(1L);

        assertEquals(1, result.size());
        assertEquals("http://url", result.get(0).getUrl());
    }

    @Test
    void delete_Success() {
        StoredFile file = new StoredFile();
        file.setId(1L);
        file.setBucketName("test-bucket");
        file.setObjectName("obj");
        DemandeCongeEntity demande = new DemandeCongeEntity();
        demande.setStatut(LeaveStatus.EN_ATTENTE);
        file.setDemandeConge(demande);

        when(storedFileRepository.findById(1L)).thenReturn(Optional.of(file));

        leaveDocumentService.delete(1L);

        verify(minioStorageService).deleteFile("test-bucket", "obj");
        verify(storedFileRepository).delete(file);
    }
}
