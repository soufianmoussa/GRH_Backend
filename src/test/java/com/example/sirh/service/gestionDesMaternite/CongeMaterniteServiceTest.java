package com.example.sirh.service.gestionDesMaternite;

import com.example.sirh.dto.gestionDesMaternite.CongeMaterniteCreateUpdateRequest;
import com.example.sirh.dto.gestionDesMaternite.CongeMaterniteDto;
import com.example.sirh.entity.gestionDesMaternite.CongeMaternite;
import com.example.sirh.entity.agent.Agent;
import com.example.sirh.exception.ResourceNotFoundException;
import com.example.sirh.mapper.gestionDesMaternite.CongeMaterniteMapper;
import com.example.sirh.repository.gestionDesMaternite.CongeMaterniteRepository;
import com.example.sirh.repository.agent.AgentRepository;
import com.example.sirh.service.gestionDesMaternite.impl.CongeMaterniteServiceImpl;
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
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CongeMaterniteServiceTest {

    @Mock
    private CongeMaterniteRepository repository;

    @Mock
    private AgentRepository agentRepository;

    @Mock
    private CongeMaterniteMapper mapper;

    @InjectMocks
    private CongeMaterniteServiceImpl service;

    private CongeMaternite entity;
    private CongeMaterniteCreateUpdateRequest request;
    private CongeMaterniteDto dto;
    private Agent agent;

    @BeforeEach
    void setUp() {
        agent = new Agent();
        agent.setId(1L);

        entity = new CongeMaternite();
        entity.setId(1L);
        entity.setAgent(agent);
        entity.setDateDebut(LocalDate.of(2025, 1, 1));

        request = new CongeMaterniteCreateUpdateRequest();
        request.setAgentId(1L);
        request.setDateDebut(LocalDate.of(2025, 1, 1));

        dto = new CongeMaterniteDto();
        dto.setId(1L);
        dto.setAgentId(1L);
        dto.setDateDebut(LocalDate.of(2025, 1, 1));
    }

    @Test
    void shouldFindByIdSuccessfully() {
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(mapper.toDto(entity)).thenReturn(dto);

        CongeMaterniteDto result = service.findById(1L);

        assertNotNull(result);
        assertEquals(LocalDate.of(2025, 1, 1), result.getDateDebut());
        verify(repository, times(1)).findById(1L);
    }

    @Test
    void shouldThrowExceptionWhenFindByIdNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> service.findById(99L)
        );

        assertEquals("CongeMaternite not found id=99", exception.getMessage());
    }

    @Test
    void shouldCreateSuccessfully() {
        when(mapper.toEntity(request)).thenReturn(entity);
        when(agentRepository.findById(1L)).thenReturn(Optional.of(agent));
        when(repository.save(any(CongeMaternite.class))).thenReturn(entity);
        when(mapper.toDto(entity)).thenReturn(dto);

        CongeMaterniteDto result = service.create(request);

        assertNotNull(result);
        assertEquals(LocalDate.of(2025, 1, 1), result.getDateDebut());
        verify(repository, times(1)).save(any(CongeMaternite.class));
    }

    @Test
    void shouldThrowExceptionWhenCreateAgentNotFound() {
        when(mapper.toEntity(request)).thenReturn(entity);
        when(agentRepository.findById(1L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> service.create(request)
        );

        assertEquals("Agent not found id=1", exception.getMessage());
    }

    @Test
    void shouldUpdateSuccessfully() {
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(agentRepository.findById(1L)).thenReturn(Optional.of(agent));
        doNothing().when(mapper).updateEntityFromRequest(any(CongeMaterniteCreateUpdateRequest.class), any(CongeMaternite.class));
        when(repository.save(any(CongeMaternite.class))).thenReturn(entity);
        when(mapper.toDto(entity)).thenReturn(dto);

        CongeMaterniteDto result = service.update(1L, request);

        assertNotNull(result);
        assertEquals(LocalDate.of(2025, 1, 1), result.getDateDebut());
        verify(repository, times(1)).save(any(CongeMaternite.class));
    }

    @Test
    void shouldDeleteSuccessfully() {
        when(repository.existsById(1L)).thenReturn(true);
        doNothing().when(repository).deleteById(1L);

        service.delete(1L);

        verify(repository, times(1)).deleteById(1L);
    }
}
