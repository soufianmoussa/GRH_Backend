package com.example.sirh.modules.diplomas.service;


import com.example.sirh.modules.diplomas.service.impl.DiplomeServiceImpl;
import com.example.sirh.modules.diplomas.dto.DiplomeCreateUpdateRequest;
import com.example.sirh.modules.diplomas.dto.DiplomeDto;
import com.example.sirh.modules.diplomas.entity.DiplomeEntity;
import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.shared.exception.ResourceNotFoundException;
import com.example.sirh.modules.diplomas.mapper.DiplomeMapper;
import com.example.sirh.modules.diplomas.repository.DiplomeRepository;
import com.example.sirh.modules.diplomas.repository.EtablissementRepository;
import com.example.sirh.modules.diplomas.repository.NiveauDiplomeRepository;
import com.example.sirh.modules.diplomas.repository.SpecialiteRepository;
import com.example.sirh.modules.agent.repository.AgentRepository;
import com.example.sirh.modules.auth.service.ISecurityScopeService;
import com.example.sirh.modules.documents.repository.StoredFileRepository;
import com.example.sirh.modules.documents.service.MinioStorageService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class DiplomeServiceTest {

    @Mock
    private DiplomeRepository repository;

    @Mock
    private AgentRepository agentRepository;

    @Mock
    private DiplomeMapper mapper;

    @Mock
    private NiveauDiplomeRepository niveauDiplomeRepository;

    @Mock
    private EtablissementRepository etablissementRepository;

    @Mock
    private SpecialiteRepository specialiteRepository;

    @Mock
    private StoredFileRepository storedFileRepository;

    @Mock
    private MinioStorageService minioStorageService;

    @Mock
    private ISecurityScopeService securityScopeService;

    @InjectMocks
    private DiplomeServiceImpl service;

    private DiplomeEntity entity;
    private DiplomeCreateUpdateRequest request;
    private DiplomeDto dto;
    private Agent agent;

    @BeforeEach
    void setUp() {
        agent = new Agent();
        agent.setId(1L);
        agent.setMatricule("12345");

        entity = new DiplomeEntity();
        entity.setId(1L);
        entity.setAgent(agent);

        request = new DiplomeCreateUpdateRequest();
        request.setAgentId(1L);

        dto = new DiplomeDto();
        dto.setId(1L);
        dto.setAgentId(1L);
    }

    @Test
    void shouldFindByIdSuccessfully() {
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        doNothing().when(securityScopeService).requireOwnershipByMatricule("12345");
        when(storedFileRepository.findByDiplomeId(1L)).thenReturn(Optional.empty());
        when(mapper.toDto(entity)).thenReturn(dto);

        DiplomeDto result = service.findById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getAgentId());
        verify(repository, times(1)).findById(1L);
    }

    @Test
    void shouldThrowExceptionWhenFindByIdNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> service.findById(99L)
        );

        assertEquals("Diplôme non trouvé avec l'id=99", exception.getMessage());
    }

    @Test
    void shouldCreateSuccessfully() {
        when(mapper.toEntity(request)).thenReturn(entity);
        when(agentRepository.findById(1L)).thenReturn(Optional.of(agent));
        when(repository.existsByAgentIdAndNiveauIdAndSpecialiteId(any(), any(), any())).thenReturn(false);
        when(repository.save(any(DiplomeEntity.class))).thenReturn(entity);
        when(storedFileRepository.findByDiplomeId(1L)).thenReturn(Optional.empty());
        when(mapper.toDto(entity)).thenReturn(dto);

        DiplomeDto result = service.create(request);

        assertNotNull(result);
        assertEquals(1L, result.getAgentId());
        verify(repository, times(1)).save(any(DiplomeEntity.class));
    }

    @Test
    void shouldDeleteSuccessfully() {
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        doNothing().when(securityScopeService).requireOwnershipByMatricule("12345");
        when(storedFileRepository.findByDiplomeId(1L)).thenReturn(Optional.empty());
        doNothing().when(repository).deleteById(1L);

        service.delete(1L);

        verify(repository, times(1)).deleteById(1L);
    }
}
