package com.example.sirh.service.gestionOrganisationelle;

import com.example.sirh.dto.gestionOrganisationelle.ResponsableUniteCreateUpdateRequest;
import com.example.sirh.dto.gestionOrganisationelle.ResponsableUniteDto;
import com.example.sirh.entity.agent.Agent;
import com.example.sirh.entity.gestionOrganisationelle.ResponsableUniteEntity;
import com.example.sirh.entity.gestionOrganisationelle.UniteStructurelleEntity;
import com.example.sirh.exception.BadRequestException;
import com.example.sirh.exception.ResourceNotFoundException;
import com.example.sirh.mapper.gestionOrganisationelle.ResponsableUniteMapper;
import com.example.sirh.repository.agent.AgentRepository;
import com.example.sirh.repository.gestionOrganisationelle.AffectationAgentPosteRepository;
import com.example.sirh.repository.gestionOrganisationelle.ResponsableUniteRepository;
import com.example.sirh.repository.gestionOrganisationelle.UniteStructurelleRepository;
import com.example.sirh.service.gestionOrganisationelle.impl.ResponsableUniteServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ResponsableUniteServiceTest {

    @Mock
    private ResponsableUniteRepository repository;

    @Mock
    private ResponsableUniteMapper mapper;

    @Mock
    private UniteStructurelleRepository uniteRepository;

    @Mock
    private AgentRepository agentRepository;

    @Mock
    private AffectationAgentPosteRepository affectationAgentPosteRepository;

    @InjectMocks
    private ResponsableUniteServiceImpl service;

    private ResponsableUniteDto dto;
    private ResponsableUniteCreateUpdateRequest createUpdateRequest;
    private ResponsableUniteEntity entity;
    private UniteStructurelleEntity uniteEntity;
    private Agent agentEntity;

    @BeforeEach
    void setUp() {
        dto = new ResponsableUniteDto();
        dto.setId(1L);
        dto.setUniteId(10L);
        dto.setAgentId(100L);
        dto.setDateDebut(LocalDate.of(2023, 1, 1));
        dto.setDateFin(LocalDate.of(2024, 1, 1));

        createUpdateRequest = new ResponsableUniteCreateUpdateRequest();
        createUpdateRequest.setUniteId(10L);
        createUpdateRequest.setAgentId(100L);
        createUpdateRequest.setDateDebut(LocalDate.of(2023, 1, 1));
        createUpdateRequest.setDateFin(LocalDate.of(2024, 1, 1));

        uniteEntity = new UniteStructurelleEntity();
        uniteEntity.setId(10L);

        agentEntity = new Agent();
        agentEntity.setId(100L);

        entity = new ResponsableUniteEntity();
        entity.setId(1L);
        entity.setUnite(uniteEntity);
        entity.setAgent(agentEntity);
        entity.setDateDebut(LocalDate.of(2023, 1, 1));
        entity.setDateFin(LocalDate.of(2024, 1, 1));
    }

    @Test
    void shouldCreateSuccessfully() {
        // Arrange
        when(mapper.toEntity(any(ResponsableUniteCreateUpdateRequest.class))).thenReturn(entity);
        when(uniteRepository.findById(10L)).thenReturn(Optional.of(uniteEntity));
        when(agentRepository.findById(100L)).thenReturn(Optional.of(agentEntity));
        when(affectationAgentPosteRepository.existsActiveAffectationForAgentInUnite(100L, 10L)).thenReturn(true);
        when(repository.save(any(ResponsableUniteEntity.class))).thenReturn(entity);
        when(mapper.toDto(any(ResponsableUniteEntity.class))).thenReturn(dto);

        // Act
        ResponsableUniteDto result = service.create(createUpdateRequest);

        // Assert
        assertNotNull(result);
        assertEquals(10L, result.getUniteId());
        assertEquals(100L, result.getAgentId());

        verify(uniteRepository, times(1)).findById(10L);
        verify(agentRepository, times(1)).findById(100L);
        verify(affectationAgentPosteRepository, times(1)).existsActiveAffectationForAgentInUnite(100L, 10L);
        verify(repository, times(1)).save(any(ResponsableUniteEntity.class));
        verify(mapper, times(1)).toEntity(createUpdateRequest);
        verify(mapper, times(1)).toDto(entity);
    }

    @Test
    void shouldFindByIdSuccessfully() {
        // Arrange
        Long id = 1L;
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(mapper.toDto(entity)).thenReturn(dto);

        // Act
        ResponsableUniteDto retrieved = service.findById(id);

        // Assert
        assertNotNull(retrieved);
        assertEquals(id, retrieved.getId());
        assertEquals(10L, retrieved.getUniteId());
        assertEquals(100L, retrieved.getAgentId());

        verify(repository, times(1)).findById(id);
    }

    @Test
    void shouldThrowExceptionWhenNotFoundById() {
        // Arrange
        long invalidId = 99L;
        when(repository.findById(invalidId)).thenReturn(Optional.empty());

        // Act & Assert
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> service.findById(invalidId)
        );

        assertEquals("ResponsableUnite non trouvé avec l'id=" + invalidId, exception.getMessage());
        verify(repository, times(1)).findById(invalidId);
    }

    @Test
    void shouldThrowExceptionWhenDeletingNonExistent() {
        // Arrange
        long invalidId = 88L;
        when(repository.existsById(invalidId)).thenReturn(false);

        // Act & Assert
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> service.delete(invalidId)
        );

        assertEquals("ResponsableUnite non trouvé avec l'id=" + invalidId, exception.getMessage());
        
        verify(repository, times(1)).existsById(invalidId);
        verify(repository, never()).deleteById(anyLong());
    }

    @Test
    void shouldThrowExceptionWhenUniteNotFoundOnCreate() {
        // Arrange
        when(mapper.toEntity(any(ResponsableUniteCreateUpdateRequest.class))).thenReturn(entity);
        when(uniteRepository.findById(10L)).thenReturn(Optional.empty());

        // Act & Assert
        BadRequestException exception = assertThrows(
                BadRequestException.class,
                () -> service.create(createUpdateRequest)
        );

        assertEquals("Unité introuvable avec l'id=10", exception.getMessage());
        verify(repository, never()).save(any(ResponsableUniteEntity.class));
    }

    @Test
    void shouldThrowExceptionWhenAgentNotFoundOnCreate() {
        // Arrange
        when(mapper.toEntity(any(ResponsableUniteCreateUpdateRequest.class))).thenReturn(entity);
        when(uniteRepository.findById(10L)).thenReturn(Optional.of(uniteEntity));
        when(agentRepository.findById(100L)).thenReturn(Optional.empty());

        // Act & Assert
        BadRequestException exception = assertThrows(
                BadRequestException.class,
                () -> service.create(createUpdateRequest)
        );

        assertEquals("Agent introuvable avec l'id=100", exception.getMessage());
        verify(repository, never()).save(any(ResponsableUniteEntity.class));
    }

    @Test
    void shouldThrowExceptionWhenAgentNotAffectedToUniteOnCreate() {
        // Arrange
        when(mapper.toEntity(any(ResponsableUniteCreateUpdateRequest.class))).thenReturn(entity);
        when(uniteRepository.findById(10L)).thenReturn(Optional.of(uniteEntity));
        when(agentRepository.findById(100L)).thenReturn(Optional.of(agentEntity));
        when(affectationAgentPosteRepository.existsActiveAffectationForAgentInUnite(100L, 10L)).thenReturn(false);

        // Act & Assert
        BadRequestException exception = assertThrows(
                BadRequestException.class,
                () -> service.create(createUpdateRequest)
        );

        assertEquals("L'agent sélectionné doit être préalablement affecté à cette unité structurelle.", exception.getMessage());
        verify(repository, never()).save(any(ResponsableUniteEntity.class));
    }
}
