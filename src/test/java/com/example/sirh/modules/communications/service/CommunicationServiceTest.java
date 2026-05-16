package com.example.sirh.modules.communications.service;

import com.example.sirh.modules.communications.dto.CommunicationCreateUpdateRequest;
import com.example.sirh.modules.communications.dto.CommunicationDto;
import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.modules.communications.entity.CommunicationEntity;
import com.example.sirh.shared.exception.ResourceNotFoundException;
import com.example.sirh.modules.communications.mapper.CommunicationMapper;
import com.example.sirh.modules.agent.repository.AgentRepository;
import com.example.sirh.modules.communications.repository.CommunicationRepository;
import com.example.sirh.modules.communications.service.impl.CommunicationServiceImpl;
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
public class CommunicationServiceTest {

    @Mock
    private CommunicationRepository repository;

    @Mock
    private AgentRepository agentRepository;

    @Mock
    private CommunicationMapper mapper;

    @InjectMocks
    private CommunicationServiceImpl service;

    private CommunicationEntity entity;
    private CommunicationCreateUpdateRequest request;
    private CommunicationDto dto;
    private Agent agent;

    @BeforeEach
    void setUp() {
        agent = new Agent();
        agent.setId(1L);

        entity = new CommunicationEntity();
        entity.setId(1L);
        entity.setAgent(agent);
        entity.setEmail("test@example.com");
        entity.setTelephoneDomicile("123456789");

        request = new CommunicationCreateUpdateRequest();
        request.setAgentId(1L);
        request.setEmail("test@example.com");
        request.setTelephoneDomicile("123456789");

        dto = new CommunicationDto();
        dto.setId(1L);
        dto.setAgentId(1L);
        dto.setEmail("test@example.com");
        dto.setTelephoneDomicile("123456789");
    }

    @Test
    void shouldFindByIdSuccessfully() {
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(mapper.toDto(entity)).thenReturn(dto);

        CommunicationDto result = service.findById(1L);

        assertNotNull(result);
        assertEquals("test@example.com", result.getEmail());
        verify(repository, times(1)).findById(1L);
    }

    @Test
    void shouldThrowExceptionWhenFindByIdNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> service.findById(99L)
        );

        assertEquals("Communication not found with id=99", exception.getMessage());
    }

    @Test
    void shouldCreateSuccessfully() {
        when(agentRepository.findById(1L)).thenReturn(Optional.of(agent));
        when(mapper.toEntity(request)).thenReturn(entity);
        when(repository.save(any(CommunicationEntity.class))).thenReturn(entity);
        when(mapper.toDto(entity)).thenReturn(dto);

        CommunicationDto result = service.create(request);

        assertNotNull(result);
        assertEquals("test@example.com", result.getEmail());
        verify(repository, times(1)).save(any(CommunicationEntity.class));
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
        doNothing().when(mapper).updateEntityFromRequest(any(CommunicationCreateUpdateRequest.class), any(CommunicationEntity.class));
        when(repository.save(any(CommunicationEntity.class))).thenReturn(entity);
        when(mapper.toDto(entity)).thenReturn(dto);

        CommunicationDto result = service.update(1L, request);

        assertNotNull(result);
        assertEquals("test@example.com", result.getEmail());
        verify(repository, times(1)).save(any(CommunicationEntity.class));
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
