package com.example.sirh.modules.career.service;

import com.example.sirh.modules.career.dto.AncienneteCreateUpdateRequest;
import com.example.sirh.modules.career.dto.AncienneteDto;
import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.modules.career.entity.AncienneteEntity;
import com.example.sirh.shared.exception.ResourceNotFoundException;
import com.example.sirh.modules.career.mapper.AncienneteMapper;
import com.example.sirh.modules.agent.repository.AgentRepository;
import com.example.sirh.modules.career.repository.AncienneteRepository;
import com.example.sirh.modules.career.service.impl.AncienneteServiceImpl;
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
public class AncienneteServiceTest {

    @Mock
    private AncienneteRepository repository;

    @Mock
    private AgentRepository agentRepository;

    @Mock
    private AncienneteMapper mapper;

    @InjectMocks
    private AncienneteServiceImpl service;

    private AncienneteEntity entity;
    private AncienneteCreateUpdateRequest request;
    private AncienneteDto dto;
    private Agent agent;

    @BeforeEach
    void setUp() {
        agent = new Agent();
        agent.setId(1L);

        entity = new AncienneteEntity();
        entity.setId(1L);
        entity.setAgent(agent);
        entity.setAdmin(LocalDate.of(2020, 1, 1));
        entity.setCadre(LocalDate.of(2021, 1, 1));

        request = new AncienneteCreateUpdateRequest();
        request.setAgentId(1L);
        request.setAdmin(LocalDate.of(2020, 1, 1));
        request.setCadre(LocalDate.of(2021, 1, 1));

        dto = new AncienneteDto();
        dto.setId(1L);
        dto.setAgentId(1L);
        dto.setAdmin(LocalDate.of(2020, 1, 1));
        dto.setCadre(LocalDate.of(2021, 1, 1));
    }

    @Test
    void shouldFindByIdSuccessfully() {
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(mapper.toDto(entity)).thenReturn(dto);

        AncienneteDto result = service.findById(1L);

        assertNotNull(result);
        assertEquals(LocalDate.of(2020, 1, 1), result.getAdmin());
        verify(repository, times(1)).findById(1L);
    }

    @Test
    void shouldThrowExceptionWhenFindByIdNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> service.findById(99L)
        );

        assertEquals("Anciennete not found with id=99", exception.getMessage());
    }

    @Test
    void shouldCreateSuccessfully() {
        when(agentRepository.findById(1L)).thenReturn(Optional.of(agent));
        when(mapper.toEntity(request)).thenReturn(entity);
        when(repository.save(any(AncienneteEntity.class))).thenReturn(entity);
        when(mapper.toDto(entity)).thenReturn(dto);

        AncienneteDto result = service.create(request);

        assertNotNull(result);
        assertEquals(LocalDate.of(2020, 1, 1), result.getAdmin());
        verify(repository, times(1)).save(any(AncienneteEntity.class));
    }

    @Test
    void shouldThrowExceptionWhenCreateAgentNotFound() {
        when(agentRepository.findById(1L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> service.create(request)
        );

        assertEquals("Agent not found with id=1", exception.getMessage());
    }

    @Test
    void shouldUpdateSuccessfully() {
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(agentRepository.findById(1L)).thenReturn(Optional.of(agent));
        doNothing().when(mapper).updateEntityFromRequest(any(AncienneteCreateUpdateRequest.class), any(AncienneteEntity.class));
        when(repository.save(any(AncienneteEntity.class))).thenReturn(entity);
        when(mapper.toDto(entity)).thenReturn(dto);

        AncienneteDto result = service.update(1L, request);

        assertNotNull(result);
        assertEquals(LocalDate.of(2020, 1, 1), result.getAdmin());
        verify(repository, times(1)).save(any(AncienneteEntity.class));
    }

    @Test
    void shouldThrowExceptionWhenUpdateAgentNotFound() {
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(agentRepository.findById(1L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> service.update(1L, request)
        );

        assertEquals("Agent not found with id=1", exception.getMessage());
    }

    @Test
    void shouldDeleteSuccessfully() {
        when(repository.existsById(1L)).thenReturn(true);
        doNothing().when(repository).deleteById(1L);

        service.delete(1L);

        verify(repository, times(1)).deleteById(1L);
    }
}
