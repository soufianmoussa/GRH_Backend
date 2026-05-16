package com.example.sirh.modules.payroll.service;


import com.example.sirh.modules.payroll.service.impl.PrimeServiceImpl;
import com.example.sirh.modules.payroll.dto.PrimeCreateUpdateRequest;
import com.example.sirh.modules.payroll.dto.PrimeDto;
import com.example.sirh.modules.payroll.entity.PrimeExtraBudgEntity;
import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.shared.exception.ResourceNotFoundException;
import com.example.sirh.modules.payroll.mapper.PrimeMapper;
import com.example.sirh.modules.payroll.repository.PrimeRepository;
import com.example.sirh.modules.agent.repository.AgentRepository;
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
public class PrimeServiceTest {

    @Mock
    private PrimeRepository repository;

    @Mock
    private AgentRepository agentRepository;

    @Mock
    private PrimeMapper mapper;

    @InjectMocks
    private PrimeServiceImpl service;

    private PrimeExtraBudgEntity entity;
    private PrimeCreateUpdateRequest request;
    private PrimeDto dto;
    private Agent agent;

    @BeforeEach
    void setUp() {
        agent = new Agent();
        agent.setId(1L);

        entity = new PrimeExtraBudgEntity();
        entity.setId(1L);
        entity.setAgent(agent);
        entity.setPrimeBase(new BigDecimal("1000.00"));

        request = new PrimeCreateUpdateRequest();
        request.setAgentId(1L);
        request.setPrimeBase(new BigDecimal("1000.00"));

        dto = new PrimeDto();
        dto.setId(1L);
        dto.setAgentId(1L);
        dto.setPrimeBase(new BigDecimal("1000.00"));
    }

    @Test
    void shouldFindByIdSuccessfully() {
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(mapper.toDto(entity)).thenReturn(dto);

        PrimeDto result = service.findById(1L);

        assertNotNull(result);
        assertEquals(new BigDecimal("1000.00"), result.getPrimeBase());
        verify(repository, times(1)).findById(1L);
    }

    @Test
    void shouldThrowExceptionWhenFindByIdNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> service.findById(99L)
        );

        assertEquals("Prime not found with id=99", exception.getMessage());
    }

    @Test
    void shouldCreateSuccessfully() {
        when(mapper.toEntity(request)).thenReturn(entity);
        when(agentRepository.findById(1L)).thenReturn(Optional.of(agent));
        when(repository.save(any(PrimeExtraBudgEntity.class))).thenReturn(entity);
        when(mapper.toDto(entity)).thenReturn(dto);

        PrimeDto result = service.create(request);

        assertNotNull(result);
        assertEquals(new BigDecimal("1000.00"), result.getPrimeBase());
        verify(repository, times(1)).save(any(PrimeExtraBudgEntity.class));
    }

    @Test
    void shouldThrowExceptionWhenCreateAgentNotFound() {
        when(mapper.toEntity(request)).thenReturn(entity);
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
        doNothing().when(mapper).updateEntityFromRequest(any(PrimeCreateUpdateRequest.class), any(PrimeExtraBudgEntity.class));
        when(agentRepository.findById(1L)).thenReturn(Optional.of(agent));
        when(repository.save(any(PrimeExtraBudgEntity.class))).thenReturn(entity);
        when(mapper.toDto(entity)).thenReturn(dto);

        PrimeDto result = service.update(1L, request);

        assertNotNull(result);
        assertEquals(new BigDecimal("1000.00"), result.getPrimeBase());
        verify(repository, times(1)).save(any(PrimeExtraBudgEntity.class));
    }

    @Test
    void shouldDeleteSuccessfully() {
        when(repository.existsById(1L)).thenReturn(true);
        doNothing().when(repository).deleteById(1L);

        service.delete(1L);

        verify(repository, times(1)).deleteById(1L);
    }
}

