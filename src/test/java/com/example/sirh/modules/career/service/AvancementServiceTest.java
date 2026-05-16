package com.example.sirh.modules.career.service;

import com.example.sirh.modules.career.dto.AvancementCreateUpdateRequest;
import com.example.sirh.modules.career.dto.AvancementDto;
import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.modules.career.entity.AvancementEntity;
import com.example.sirh.shared.exception.ResourceNotFoundException;
import com.example.sirh.modules.career.mapper.AvancementMapper;
import com.example.sirh.modules.agent.repository.AgentRepository;
import com.example.sirh.modules.career.repository.AvancementRepository;
import com.example.sirh.modules.career.service.impl.AvancementServiceImpl;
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
public class AvancementServiceTest {

    @Mock
    private AvancementRepository repository;

    @Mock
    private AgentRepository agentRepository;

    @Mock
    private AvancementMapper mapper;

    @InjectMocks
    private AvancementServiceImpl service;

    private AvancementEntity entity;
    private AvancementCreateUpdateRequest request;
    private AvancementDto dto;
    private Agent agent;

    @BeforeEach
    void setUp() {
        agent = new Agent();
        agent.setId(1L);

        entity = new AvancementEntity();
        entity.setId(1L);
        entity.setAgent(agent);
        entity.setEchelle("TestEchelle");
        entity.setDateEffet(LocalDate.of(2020, 1, 1));

        request = new AvancementCreateUpdateRequest();
        request.setAgentId(1L);
        request.setEchelle("TestEchelle");
        request.setDateEffet(LocalDate.of(2020, 1, 1));

        dto = new AvancementDto();
        dto.setId(1L);
        dto.setAgentId(1L);
        dto.setEchelle("TestEchelle");
        dto.setDateEffet(LocalDate.of(2020, 1, 1));
    }

    @Test
    void shouldFindByIdSuccessfully() {
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(mapper.toDto(entity)).thenReturn(dto);

        AvancementDto result = service.findById(1L);

        assertNotNull(result);
        assertEquals("TestEchelle", result.getEchelle());
        verify(repository, times(1)).findById(1L);
    }

    @Test
    void shouldThrowExceptionWhenFindByIdNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> service.findById(99L)
        );

        assertEquals("Avancement not found with id=99", exception.getMessage());
    }

    @Test
    void shouldCreateSuccessfully() {
        when(agentRepository.findById(1L)).thenReturn(Optional.of(agent));
        when(mapper.toEntity(request)).thenReturn(entity);
        when(repository.save(any(AvancementEntity.class))).thenReturn(entity);
        when(mapper.toDto(entity)).thenReturn(dto);

        AvancementDto result = service.create(request);

        assertNotNull(result);
        assertEquals("TestEchelle", result.getEchelle());
        verify(repository, times(1)).save(any(AvancementEntity.class));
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
        doNothing().when(mapper).updateEntityFromRequest(any(AvancementCreateUpdateRequest.class), any(AvancementEntity.class));
        when(repository.save(any(AvancementEntity.class))).thenReturn(entity);
        when(mapper.toDto(entity)).thenReturn(dto);

        AvancementDto result = service.update(1L, request);

        assertNotNull(result);
        assertEquals("TestEchelle", result.getEchelle());
        verify(repository, times(1)).save(any(AvancementEntity.class));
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
