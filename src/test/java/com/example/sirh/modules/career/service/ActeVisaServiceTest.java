package com.example.sirh.modules.career.service;

import com.example.sirh.modules.career.dto.ActeVisaCreateUpdateRequest;
import com.example.sirh.modules.career.dto.ActeVisaDto;
import com.example.sirh.modules.career.entity.ActeVisaEntity;
import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.shared.exception.ResourceNotFoundException;
import com.example.sirh.modules.career.mapper.ActeVisaMapper;
import com.example.sirh.modules.career.repository.ActeVisaRepository;
import com.example.sirh.modules.agent.repository.AgentRepository;
import com.example.sirh.modules.career.service.impl.ActeVisaServiceImpl;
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
public class ActeVisaServiceTest {

    @Mock
    private ActeVisaRepository repository;

    @Mock
    private AgentRepository agentRepository;

    @Mock
    private ActeVisaMapper mapper;

    @InjectMocks
    private ActeVisaServiceImpl service;

    private ActeVisaEntity entity;
    private ActeVisaCreateUpdateRequest request;
    private ActeVisaDto dto;
    private Agent agent;

    @BeforeEach
    void setUp() {
        agent = new Agent();
        agent.setId(1L);

        entity = new ActeVisaEntity();
        entity.setId(1L);
        entity.setAgent(agent);
        entity.setActe("TestActe");

        request = new ActeVisaCreateUpdateRequest();
        request.setAgentId(1L);
        request.setActe("TestActe");

        dto = new ActeVisaDto();
        dto.setId(1L);
        dto.setAgentId(1L);
        dto.setActe("TestActe");
    }

    @Test
    void shouldFindByIdSuccessfully() {
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(mapper.toDto(entity)).thenReturn(dto);

        ActeVisaDto result = service.findById(1L);

        assertNotNull(result);
        assertEquals("TestActe", result.getActe());
        verify(repository, times(1)).findById(1L);
    }

    @Test
    void shouldThrowExceptionWhenFindByIdNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> service.findById(99L)
        );

        assertEquals("ActeVisa not found with id=99", exception.getMessage());
    }

    @Test
    void shouldCreateSuccessfully() {
        when(mapper.toEntity(request)).thenReturn(entity);
        when(agentRepository.findById(1L)).thenReturn(Optional.of(agent));
        when(repository.save(any(ActeVisaEntity.class))).thenReturn(entity);
        when(mapper.toDto(entity)).thenReturn(dto);

        ActeVisaDto result = service.create(request);

        assertNotNull(result);
        assertEquals("TestActe", result.getActe());
        verify(repository, times(1)).save(any(ActeVisaEntity.class));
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
        doNothing().when(mapper).updateEntityFromRequest(any(ActeVisaCreateUpdateRequest.class), any(ActeVisaEntity.class));
        when(repository.save(any(ActeVisaEntity.class))).thenReturn(entity);
        when(mapper.toDto(entity)).thenReturn(dto);

        ActeVisaDto result = service.update(1L, request);

        assertNotNull(result);
        assertEquals("TestActe", result.getActe());
        verify(repository, times(1)).save(any(ActeVisaEntity.class));
    }

    @Test
    void shouldDeleteSuccessfully() {
        when(repository.existsById(1L)).thenReturn(true);
        doNothing().when(repository).deleteById(1L);

        service.delete(1L);

        verify(repository, times(1)).deleteById(1L);
    }
}
