package com.example.sirh.service.gestionDesMaternite;

import com.example.sirh.dto.gestionDesMaternite.AccidentMaladieCreateUpdateRequest;
import com.example.sirh.dto.gestionDesMaternite.AccidentMaladieDto;
import com.example.sirh.entity.gestionDesMaternite.AccidentMaladie;
import com.example.sirh.entity.agent.Agent;
import com.example.sirh.exception.ResourceNotFoundException;
import com.example.sirh.mapper.gestionDesMaternite.AccidentMaladieMapper;
import com.example.sirh.repository.gestionDesMaternite.AccidentMaladieRepository;
import com.example.sirh.repository.agent.AgentRepository;
import com.example.sirh.service.gestionDesMaternite.impl.AccidentMaladieServiceImpl;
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
public class AccidentMaladieServiceTest {

    @Mock
    private AccidentMaladieRepository repository;

    @Mock
    private AgentRepository agentRepository;

    @Mock
    private AccidentMaladieMapper mapper;

    @InjectMocks
    private AccidentMaladieServiceImpl service;

    private AccidentMaladie entity;
    private AccidentMaladieCreateUpdateRequest request;
    private AccidentMaladieDto dto;
    private Agent agent;

    @BeforeEach
    void setUp() {
        agent = new Agent();
        agent.setId(1L);

        entity = new AccidentMaladie();
        entity.setId(1L);
        entity.setAgent(agent);
        entity.setCategorieMaladie("TestMaladie");

        request = new AccidentMaladieCreateUpdateRequest();
        request.setAgentId(1L);
        request.setCategorieMaladie("TestMaladie");

        dto = new AccidentMaladieDto();
        dto.setId(1L);
        dto.setAgentId(1L);
        dto.setCategorieMaladie("TestMaladie");
    }

    @Test
    void shouldFindByIdSuccessfully() {
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(mapper.toDto(entity)).thenReturn(dto);

        AccidentMaladieDto result = service.findById(1L);

        assertNotNull(result);
        assertEquals("TestMaladie", result.getCategorieMaladie());
        verify(repository, times(1)).findById(1L);
    }

    @Test
    void shouldThrowExceptionWhenFindByIdNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> service.findById(99L)
        );

        assertEquals("AccidentMaladie not found id=99", exception.getMessage());
    }

    @Test
    void shouldCreateSuccessfully() {
        when(mapper.toEntity(request)).thenReturn(entity);
        when(agentRepository.findById(1L)).thenReturn(Optional.of(agent));
        when(repository.save(any(AccidentMaladie.class))).thenReturn(entity);
        when(mapper.toDto(entity)).thenReturn(dto);

        AccidentMaladieDto result = service.create(request);

        assertNotNull(result);
        assertEquals("TestMaladie", result.getCategorieMaladie());
        verify(repository, times(1)).save(any(AccidentMaladie.class));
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
        doNothing().when(mapper).updateEntityFromRequest(any(AccidentMaladieCreateUpdateRequest.class), any(AccidentMaladie.class));
        when(repository.save(any(AccidentMaladie.class))).thenReturn(entity);
        when(mapper.toDto(entity)).thenReturn(dto);

        AccidentMaladieDto result = service.update(1L, request);

        assertNotNull(result);
        assertEquals("TestMaladie", result.getCategorieMaladie());
        verify(repository, times(1)).save(any(AccidentMaladie.class));
    }

    @Test
    void shouldDeleteSuccessfully() {
        when(repository.existsById(1L)).thenReturn(true);
        doNothing().when(repository).deleteById(1L);

        service.delete(1L);

        verify(repository, times(1)).deleteById(1L);
    }
}
