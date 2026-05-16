package com.example.sirh.modules.organization.service;

import com.example.sirh.modules.organization.dto.AffectationAgentPosteCreateRequest;
import com.example.sirh.modules.organization.dto.AffectationAgentPosteDto;
import com.example.sirh.modules.organization.dto.AffectationAgentPosteUpdateRequest;
import com.example.sirh.modules.organization.dto.CloseAffectationRequest;
import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.modules.organization.entity.AffectationAgentPosteEntity;
import com.example.sirh.modules.organization.entity.PosteEntity;
import com.example.sirh.modules.organization.enums.StatutAffectation;
import com.example.sirh.shared.exception.ResourceNotFoundException;
import com.example.sirh.modules.agent.mapper.AgentMapper;
import com.example.sirh.modules.organization.mapper.AffectationAgentPosteMapper;
import com.example.sirh.modules.organization.mapper.PosteMapper;
import com.example.sirh.modules.agent.repository.AgentRepository;
import com.example.sirh.modules.organization.repository.AffectationAgentPosteRepository;
import com.example.sirh.modules.organization.repository.PosteRepository;
import com.example.sirh.modules.organization.service.impl.AffectationAgentPosteServiceImpl;
import com.example.sirh.modules.organization.service.HistoriqueAffectationGenerator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AffectationAgentPosteServiceTest {

    @Mock
    private AffectationAgentPosteRepository repository;

    @Mock
    private AgentRepository agentRepository;

    @Mock
    private PosteRepository posteRepository;

    @Mock
    private AffectationAgentPosteMapper mapper;

    @Mock
    private AgentMapper agentMapper;

    @Mock
    private PosteMapper posteMapper;

    @Mock
    private HistoriqueAffectationGenerator historiqueGenerator;

    @InjectMocks
    private AffectationAgentPosteServiceImpl service;

    private AffectationAgentPosteEntity entity;
    private AffectationAgentPosteCreateRequest createRequest;
    private AffectationAgentPosteUpdateRequest updateRequest;
    private CloseAffectationRequest closeRequest;
    private AffectationAgentPosteDto dto;
    private Agent agent;
    private PosteEntity poste;

    @BeforeEach
    void setUp() {
        agent = new Agent();
        agent.setId(1L);

        poste = new PosteEntity();
        poste.setId(1L);

        entity = new AffectationAgentPosteEntity();
        entity.setId(1L);
        entity.setAgent(agent);
        entity.setPoste(poste);
        entity.setDateDebut(LocalDate.of(2023, 1, 1));
        entity.setStatut(StatutAffectation.ACTIVE);
        entity.setMotif("Test Motif");

        createRequest = new AffectationAgentPosteCreateRequest();
        createRequest.setAgentId(1L);
        createRequest.setPosteId(1L);
        createRequest.setDateDebut(LocalDate.of(2023, 1, 1));
        createRequest.setMotif("Test Motif");

        updateRequest = new AffectationAgentPosteUpdateRequest();
        updateRequest.setDateDebut(LocalDate.of(2023, 1, 1));
        updateRequest.setMotif("Updated Motif");

        closeRequest = new CloseAffectationRequest();
        closeRequest.setDateFin(LocalDate.of(2023, 12, 31));
        closeRequest.setMotif("Close Motif");

        dto = new AffectationAgentPosteDto();
        dto.setId(1L);
        dto.setAgentId(1L);
        dto.setPosteId(1L);
        dto.setDateDebut(LocalDate.of(2023, 1, 1));
        dto.setMotif("Test Motif");
    }

    @Test
    void shouldFindByIdSuccessfully() {
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(mapper.toDto(entity)).thenReturn(dto);

        AffectationAgentPosteDto result = service.findById(1L);

        assertNotNull(result);
        assertEquals("Test Motif", result.getMotif());
        verify(repository, times(1)).findById(1L);
    }

    @Test
    void shouldThrowExceptionWhenFindByIdNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> service.findById(99L)
        );

        assertEquals("Affectation introuvable, id=99", exception.getMessage());
    }

    @Test
    void shouldCreateSuccessfully() {
        when(agentRepository.findById(1L)).thenReturn(Optional.of(agent));
        when(posteRepository.findById(1L)).thenReturn(Optional.of(poste));
        
        when(repository.findOverlappingByAgentOpenEnded(1L, LocalDate.of(2023, 1, 1), 0L))
                .thenReturn(Collections.emptyList());
        when(repository.findOverlappingByPosteOpenEnded(1L, LocalDate.of(2023, 1, 1), 0L))
                .thenReturn(Collections.emptyList());

        when(repository.save(any(AffectationAgentPosteEntity.class))).thenReturn(entity);
        when(mapper.toDto(entity)).thenReturn(dto);
        doNothing().when(historiqueGenerator).recordCreation(any(AffectationAgentPosteEntity.class));

        AffectationAgentPosteDto result = service.create(createRequest);

        assertNotNull(result);
        assertEquals("Test Motif", result.getMotif());
        verify(repository, times(1)).save(any(AffectationAgentPosteEntity.class));
    }

    @Test
    void shouldUpdateSuccessfully() {
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        
        when(repository.findOverlappingByAgentOpenEnded(1L, LocalDate.of(2023, 1, 1), 1L))
                .thenReturn(Collections.emptyList());
        when(repository.findOverlappingByPosteOpenEnded(1L, LocalDate.of(2023, 1, 1), 1L))
                .thenReturn(Collections.emptyList());

        when(repository.save(any(AffectationAgentPosteEntity.class))).thenReturn(entity);
        when(mapper.toDto(entity)).thenReturn(dto);

        AffectationAgentPosteDto result = service.update(1L, updateRequest);

        assertNotNull(result);
        verify(repository, times(1)).save(any(AffectationAgentPosteEntity.class));
    }

    @Test
    void shouldDeleteSuccessfully() {
        when(repository.existsById(1L)).thenReturn(true);
        doNothing().when(repository).deleteById(1L);

        service.delete(1L);

        verify(repository, times(1)).deleteById(1L);
    }
}
