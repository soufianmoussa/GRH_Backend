package com.example.sirh.modules.payroll.service;

import com.example.sirh.modules.payroll.dto.IndemnitePermanenteDto;
import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.modules.payroll.entity.IndemnitePermanente;
import com.example.sirh.shared.exception.BadRequestException;
import com.example.sirh.shared.exception.ResourceNotFoundException;
import com.example.sirh.modules.payroll.mapper.IndemnitePermanenteMapper;
import com.example.sirh.modules.agent.repository.AgentRepository;
import com.example.sirh.modules.payroll.repository.IndemnitePermanenteRepository;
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
public class IndemnitePermanenteServiceTest {

    @Mock
    private IndemnitePermanenteRepository repository;

    @Mock
    private AgentRepository agentRepository;

    @Mock
    private IndemnitePermanenteMapper mapper;

    @InjectMocks
    private IndemnitePermanenteService service;

    private IndemnitePermanente entity;
    private IndemnitePermanenteDto dto;
    private Agent agent;

    @BeforeEach
    void setUp() {
        agent = new Agent();
        agent.setId(1L);

        entity = new IndemnitePermanente();
        entity.setId(1L);
        entity.setAgent(agent);
        entity.setRubrique("TestRubrique");

        dto = new IndemnitePermanenteDto(
                1L, 1L, "MAT123", "Nom", "Prenom", LocalDate.now(), LocalDate.now().plusDays(1), "TestRubrique", 100.0, 1.0, "Mois"
        );
    }

    @Test
    void shouldFindByIdSuccessfully() {
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(mapper.toDto(entity)).thenReturn(dto);

        IndemnitePermanenteDto result = service.getById(1L);

        assertNotNull(result);
        assertEquals("TestRubrique", result.rubrique());
        verify(repository, times(1)).findById(1L);
    }

    @Test
    void shouldThrowExceptionWhenFindByIdNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> service.getById(99L)
        );

        assertEquals("Not found id=99", exception.getMessage());
    }

    @Test
    void shouldCreateSuccessfully() {
        when(agentRepository.findById(1L)).thenReturn(Optional.of(agent));
        when(mapper.toEntity(dto)).thenReturn(entity);
        when(repository.save(any(IndemnitePermanente.class))).thenReturn(entity);
        when(mapper.toDto(entity)).thenReturn(dto);

        IndemnitePermanenteDto result = service.create(dto);

        assertNotNull(result);
        assertEquals("TestRubrique", result.rubrique());
        verify(repository, times(1)).save(any(IndemnitePermanente.class));
    }

    @Test
    void shouldThrowExceptionWhenCreateAgentNotFound() {
        when(agentRepository.findById(1L)).thenReturn(Optional.empty());

        BadRequestException exception = assertThrows(
                BadRequestException.class,
                () -> service.create(dto)
        );

        assertEquals("Agent does not exist: 1", exception.getMessage());
    }

    @Test
    void shouldUpdateSuccessfully() {
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(agentRepository.findById(1L)).thenReturn(Optional.of(agent));
        when(repository.save(any(IndemnitePermanente.class))).thenReturn(entity);
        when(mapper.toDto(entity)).thenReturn(dto);

        IndemnitePermanenteDto result = service.update(1L, dto);

        assertNotNull(result);
        assertEquals("TestRubrique", result.rubrique());
        verify(repository, times(1)).save(any(IndemnitePermanente.class));
    }

    @Test
    void shouldDeleteSuccessfully() {
        when(repository.existsById(1L)).thenReturn(true);
        doNothing().when(repository).deleteById(1L);

        service.delete(1L);

        verify(repository, times(1)).deleteById(1L);
    }
}
