package com.example.sirh.modules.training.service;
import com.example.sirh.modules.training.service.impl.*;

import com.example.sirh.modules.auth.service.ISecurityScopeService;
import com.example.sirh.modules.training.criteria.FormationCriteria;
import com.example.sirh.modules.training.dto.FormationCreateUpdateRequest;
import com.example.sirh.modules.training.dto.FormationDto;
import com.example.sirh.modules.training.entity.FormationEntity;
import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.modules.documents.entity.StoredFile;
import com.example.sirh.shared.exception.BadRequestException;
import com.example.sirh.shared.exception.ResourceNotFoundException;
import com.example.sirh.modules.training.mapper.FormationMapper;
import com.example.sirh.modules.training.repository.FormationRepository;
import com.example.sirh.modules.agent.repository.AgentRepository;
import com.example.sirh.modules.documents.repository.StoredFileRepository;
import com.example.sirh.modules.documents.service.MinioStorageService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FormationServiceImplTest {

    @Mock
    private FormationRepository repository;
    @Mock
    private FormationMapper mapper;
    @Mock
    private AgentRepository agentRepository;
    @Mock
    private ISecurityScopeService securityScopeService;
    @Mock
    private StoredFileRepository storedFileRepository;
    @Mock
    private MinioStorageService minioStorageService;

    @InjectMocks
    private FormationServiceImpl formationService;

    private Agent agent;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(formationService, "bucketName", "test-bucket");
        agent = new Agent();
        agent.setId(1L);
        agent.setMatricule("12345");
    }

    @Test
    void findAll_ReturnsPageOfFormationDto() {
        FormationCriteria criteria = new FormationCriteria();
        Pageable pageable = PageRequest.of(0, 10);
        FormationEntity entity = new FormationEntity();
        entity.setId(1L);
        entity.setAgent(agent);
        FormationDto dto = new FormationDto();
        
        when(securityScopeService.allowedMatricules()).thenReturn(null);
        when(repository.findAll(any(Specification.class), eq(pageable)))
                .thenReturn(new PageImpl<>(List.of(entity)));
        when(mapper.toDto(entity)).thenReturn(dto);
        when(storedFileRepository.findByFormationId(1L)).thenReturn(Optional.empty());

        Page<FormationDto> result = formationService.findAll(criteria, pageable);

        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        verify(repository).findAll(any(Specification.class), eq(pageable));
    }

    @Test
    void findById_Success_ReturnsFormationDto() {
        FormationEntity entity = new FormationEntity();
        entity.setId(1L);
        entity.setAgent(agent);
        FormationDto dto = new FormationDto();

        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        doNothing().when(securityScopeService).requireOwnershipByMatricule("12345");
        when(mapper.toDto(entity)).thenReturn(dto);
        when(storedFileRepository.findByFormationId(1L)).thenReturn(Optional.empty());

        FormationDto result = formationService.findById(1L);

        assertNotNull(result);
        verify(repository).findById(1L);
    }

    @Test
    void findById_NotFound_ThrowsException() {
        when(repository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> formationService.findById(1L));
    }

    @Test
    void create_Success_ReturnsFormationDto() {
        FormationCreateUpdateRequest request = new FormationCreateUpdateRequest();
        FormationEntity entity = new FormationEntity();
        entity.setId(1L);
        FormationDto dto = new FormationDto();

        when(securityScopeService.currentAgentId()).thenReturn(1L);
        when(agentRepository.findById(1L)).thenReturn(Optional.of(agent));
        when(mapper.toEntity(request)).thenReturn(entity);
        when(repository.save(entity)).thenReturn(entity);
        when(mapper.toDto(entity)).thenReturn(dto);
        when(storedFileRepository.findByFormationId(1L)).thenReturn(Optional.empty());

        FormationDto result = formationService.create(request);

        assertNotNull(result);
        verify(repository).save(entity);
    }

    @Test
    void update_Success_ReturnsFormationDto() {
        FormationCreateUpdateRequest request = new FormationCreateUpdateRequest();
        FormationEntity entity = new FormationEntity();
        entity.setId(1L);
        entity.setAgent(agent);
        FormationDto dto = new FormationDto();

        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        doNothing().when(securityScopeService).requireOwnershipByMatricule("12345");
        when(repository.save(entity)).thenReturn(entity);
        when(mapper.toDto(entity)).thenReturn(dto);
        when(storedFileRepository.findByFormationId(1L)).thenReturn(Optional.empty());

        FormationDto result = formationService.update(1L, request);

        assertNotNull(result);
        verify(mapper).updateEntityFromRequest(request, entity);
        verify(repository).save(entity);
    }

    @Test
    void delete_Success() {
        FormationEntity entity = new FormationEntity();
        entity.setId(1L);
        entity.setAgent(agent);

        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        doNothing().when(securityScopeService).requireOwnershipByMatricule("12345");
        when(storedFileRepository.findByFormationId(1L)).thenReturn(Optional.empty());

        formationService.delete(1L);

        verify(repository).deleteById(1L);
    }

    @Test
    void uploadCertificate_Success_ReturnsFormationDto() {
        FormationEntity entity = new FormationEntity();
        entity.setId(1L);
        entity.setAgent(agent);
        FormationDto dto = new FormationDto();
        MockMultipartFile file = new MockMultipartFile("file", "cert.pdf", "application/pdf", "content".getBytes());

        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        doNothing().when(securityScopeService).requireOwnershipByMatricule("12345");
        when(storedFileRepository.findByFormationId(1L)).thenReturn(Optional.empty());
        when(mapper.toDto(entity)).thenReturn(dto);

        FormationDto result = formationService.uploadCertificate(1L, file);

        assertNotNull(result);
        verify(minioStorageService).uploadFile(eq("test-bucket"), anyString(), eq(file));
        verify(storedFileRepository).save(any(StoredFile.class));
    }

    @Test
    void uploadCertificate_InvalidType_ThrowsException() {
        FormationEntity entity = new FormationEntity();
        entity.setId(1L);
        entity.setAgent(agent);
        MockMultipartFile file = new MockMultipartFile("file", "cert.txt", "text/plain", "content".getBytes());

        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        doNothing().when(securityScopeService).requireOwnershipByMatricule("12345");

        assertThrows(BadRequestException.class, () -> formationService.uploadCertificate(1L, file));
    }
}
