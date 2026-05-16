package com.example.sirh.modules.finance.service;

import com.example.sirh.modules.finance.dto.PretFinancierCreateUpdateRequest;
import com.example.sirh.modules.finance.dto.PretFinancierDto;
import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.modules.finance.entity.PretFinancierEntity;
import com.example.sirh.shared.exception.ResourceNotFoundException;
import com.example.sirh.modules.finance.mapper.PretFinancierMapper;
import com.example.sirh.modules.agent.repository.AgentRepository;
import com.example.sirh.modules.finance.repository.PretFinancierRepository;
import com.example.sirh.modules.finance.service.impl.PretFinancierServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class PretFinancierServiceTest {

    @Mock
    private PretFinancierRepository repository;

    @Mock
    private AgentRepository agentRepository;

    @Mock
    private PretFinancierMapper mapper;

    @InjectMocks
    private PretFinancierServiceImpl service;

    private PretFinancierEntity entity;
    private PretFinancierCreateUpdateRequest request;
    private PretFinancierDto dto;
    private Agent agent;

    @BeforeEach
    void setUp() {
        agent = new Agent();
        agent.setId(1L);

        entity = new PretFinancierEntity();
        entity.setId(1L);
        entity.setAgent(agent);
        entity.setTypePret("TestType");
        entity.setMontant(BigDecimal.valueOf(1000));

        request = new PretFinancierCreateUpdateRequest();
        request.setAgentId(1L);
        request.setTypePret("TestType");
        request.setMontant(BigDecimal.valueOf(1000));

        dto = new PretFinancierDto();
        dto.setId(1L);
        dto.setAgentId(1L);
        dto.setTypePret("TestType");
        dto.setMontant(BigDecimal.valueOf(1000));
    }

    @Test
    void shouldFindByIdSuccessfully() {
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(mapper.toDto(entity)).thenReturn(dto);

        PretFinancierDto result = service.findById(1L);

        assertNotNull(result);
        assertEquals("TestType", result.getTypePret());
        verify(repository, times(1)).findById(1L);
    }

    @Test
    void shouldThrowExceptionWhenFindByIdNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> service.findById(99L)
        );

        assertEquals("Pret not found with id=99", exception.getMessage());
    }

    @Test
    void shouldCreateSuccessfully() {
        when(agentRepository.findById(1L)).thenReturn(Optional.of(agent));
        when(mapper.toEntity(request)).thenReturn(entity);
        when(repository.save(any(PretFinancierEntity.class))).thenReturn(entity);
        when(mapper.toDto(entity)).thenReturn(dto);

        PretFinancierDto result = service.create(request);

        assertNotNull(result);
        assertEquals("TestType", result.getTypePret());
        verify(repository, times(1)).save(any(PretFinancierEntity.class));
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
        doNothing().when(mapper).updateEntityFromRequest(any(PretFinancierCreateUpdateRequest.class), any(PretFinancierEntity.class));
        when(repository.save(any(PretFinancierEntity.class))).thenReturn(entity);
        when(mapper.toDto(entity)).thenReturn(dto);

        PretFinancierDto result = service.update(1L, request);

        assertNotNull(result);
        assertEquals("TestType", result.getTypePret());
        verify(repository, times(1)).save(any(PretFinancierEntity.class));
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
