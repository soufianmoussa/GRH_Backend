package com.example.sirh.modules.agent.service;

import com.example.sirh.modules.agent.dto.ServiceAnterieurCreateUpdateRequest;
import com.example.sirh.modules.agent.dto.ServiceAnterieurDto;
import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.modules.agent.entity.ServiceAnterieurEntity;
import com.example.sirh.shared.exception.ResourceNotFoundException;
import com.example.sirh.modules.agent.mapper.ServiceAnterieurMapper;
import com.example.sirh.modules.agent.repository.AgentRepository;
import com.example.sirh.modules.agent.repository.ServiceAnterieurRepository;
import com.example.sirh.modules.agent.service.impl.ServiceAnterieurServiceImpl;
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
public class ServiceAnterieurServiceTest {

    @Mock
    private ServiceAnterieurRepository repository;

    @Mock
    private AgentRepository agentRepository;

    @Mock
    private ServiceAnterieurMapper mapper;

    @InjectMocks
    private ServiceAnterieurServiceImpl service;

    private ServiceAnterieurEntity entity;
    private ServiceAnterieurCreateUpdateRequest request;
    private ServiceAnterieurDto dto;
    private Agent agent;

    @BeforeEach
    void setUp() {
        agent = new Agent();
        agent.setId(1L);

        entity = new ServiceAnterieurEntity();
        entity.setId(1L);
        entity.setAgent(agent);
        entity.setLocalite("Paris");
        entity.setActivite("TestAct");

        request = new ServiceAnterieurCreateUpdateRequest();
        request.setAgentId(1L);
        request.setLocalite("Paris");
        request.setActivite("TestAct");

        dto = new ServiceAnterieurDto();
        dto.setId(1L);
        dto.setAgentId(1L);
        dto.setLocalite("Paris");
        dto.setActivite("TestAct");
    }

    @Test
    void shouldFindByIdSuccessfully() {
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(mapper.toDto(entity)).thenReturn(dto);

        ServiceAnterieurDto result = service.findById(1L);

        assertNotNull(result);
        assertEquals("Paris", result.getLocalite());
        verify(repository, times(1)).findById(1L);
    }

    @Test
    void shouldThrowExceptionWhenFindByIdNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> service.findById(99L)
        );

        assertEquals("Service antérieur not found with id=99", exception.getMessage());
    }

    @Test
    void shouldCreateSuccessfully() {
        when(agentRepository.findById(1L)).thenReturn(Optional.of(agent));
        when(mapper.toEntity(request)).thenReturn(entity);
        when(repository.save(any(ServiceAnterieurEntity.class))).thenReturn(entity);
        when(mapper.toDto(entity)).thenReturn(dto);

        ServiceAnterieurDto result = service.create(request);

        assertNotNull(result);
        assertEquals("Paris", result.getLocalite());
        verify(repository, times(1)).save(any(ServiceAnterieurEntity.class));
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
        doNothing().when(mapper).updateEntityFromRequest(any(ServiceAnterieurCreateUpdateRequest.class), any(ServiceAnterieurEntity.class));
        when(repository.save(any(ServiceAnterieurEntity.class))).thenReturn(entity);
        when(mapper.toDto(entity)).thenReturn(dto);

        ServiceAnterieurDto result = service.update(1L, request);

        assertNotNull(result);
        assertEquals("Paris", result.getLocalite());
        verify(repository, times(1)).save(any(ServiceAnterieurEntity.class));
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
