package com.example.sirh.service.referentielDesCompetences;


import com.example.sirh.service.referentielDesCompetences.impl.CompetenceNotationServiceImpl;
import com.example.sirh.dto.referentielDesCompetences.CompetenceNotationCreateUpdateRequest;
import com.example.sirh.dto.referentielDesCompetences.CompetenceNotationDto;
import com.example.sirh.entity.agent.Agent;
import com.example.sirh.entity.referentielDesCompetences.CompetenceEntity;
import com.example.sirh.entity.referentielDesCompetences.CompetenceNotationEntity;
import com.example.sirh.exception.ResourceNotFoundException;
import com.example.sirh.mapper.referentielDesCompetences.CompetenceNotationMapper;
import com.example.sirh.repository.agent.AgentRepository;
import com.example.sirh.repository.referentielDesCompetences.CompetenceNotationRepository;
import com.example.sirh.repository.referentielDesCompetences.CompetenceRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import com.example.sirh.enums.NotationEnum;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CompetenceNotationServiceTest {

    @Mock
    private CompetenceNotationRepository repository;

    @Mock
    private AgentRepository agentRepository;

    @Mock
    private CompetenceRepository competenceRepository;

    @Mock
    private CompetenceNotationMapper mapper;

    @InjectMocks
    private CompetenceNotationServiceImpl service;

    private CompetenceNotationEntity entity;
    private CompetenceNotationCreateUpdateRequest request;
    private CompetenceNotationDto dto;
    private Agent agent;
    private CompetenceEntity competence;

    @BeforeEach
    void setUp() {
        agent = new Agent();
        agent.setId(1L);

        competence = CompetenceEntity.builder()
                .id(1L)
                .build();

        entity = CompetenceNotationEntity.builder()
                .id(1L)
                .agent(agent)
                .competence(competence)
                .notation(NotationEnum.UTILE)
                .build();

        request = new CompetenceNotationCreateUpdateRequest();
        request.setAgentId(1L);
        request.setCompetenceId(1L);
        request.setNotation(NotationEnum.UTILE);

        dto = new CompetenceNotationDto();
        dto.setId(1L);
        dto.setAgentId(1L);
        dto.setCompetenceId(1L);
        dto.setNotation(NotationEnum.UTILE);
    }

    @Test
    void shouldSaveNotationSuccessfully() {
        when(agentRepository.findById(1L)).thenReturn(Optional.of(agent));
        when(competenceRepository.findById(1L)).thenReturn(Optional.of(competence));
        when(repository.findByAgentIdAndCompetenceId(1L, 1L)).thenReturn(Optional.empty());
        when(repository.save(any(CompetenceNotationEntity.class))).thenReturn(entity);
        when(mapper.toDto(entity)).thenReturn(dto);

        CompetenceNotationDto result = service.saveNotation(request);

        assertNotNull(result);
        assertEquals(NotationEnum.UTILE, result.getNotation());
        verify(repository, times(1)).save(any(CompetenceNotationEntity.class));
    }

    @Test
    void shouldThrowExceptionWhenSaveNotationAgentNotFound() {
        when(agentRepository.findById(1L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> service.saveNotation(request)
        );

        assertEquals("Agent not found with id: 1", exception.getMessage());
    }

    @Test
    void shouldGetNotationsByAgentSuccessfully() {
        when(agentRepository.existsById(1L)).thenReturn(true);
        when(repository.findAllByAgentId(1L)).thenReturn(Collections.singletonList(entity));
        when(mapper.toDto(entity)).thenReturn(dto);

        List<CompetenceNotationDto> result = service.getNotationsByAgent(1L);

        assertFalse(result.isEmpty());
        assertEquals(1, result.size());
        assertEquals(NotationEnum.UTILE, result.get(0).getNotation());
        verify(repository, times(1)).findAllByAgentId(1L);
    }

    @Test
    void shouldDeleteNotationSuccessfully() {
        when(repository.existsById(1L)).thenReturn(true);
        doNothing().when(repository).deleteById(1L);

        service.deleteNotation(1L);

        verify(repository, times(1)).deleteById(1L);
    }
}

