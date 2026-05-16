package com.example.sirh.service.gestionDesAbsences;

import com.example.sirh.dto.gestionDesAbsences.CongeAbsenceCreateUpdateRequest;
import com.example.sirh.dto.gestionDesAbsences.CongeAbsenceDto;
import com.example.sirh.entity.gestionDesAbsences.CongeAbsence;
import com.example.sirh.exception.ResourceNotFoundException;
import com.example.sirh.mapper.gestionDesAbsences.CongeAbsenceMapper;
import com.example.sirh.repository.gestionDesAbsences.CongeAbsenceRepository;
import com.example.sirh.service.gestionDesAbsences.impl.CongeAbsenceServiceImpl;
import com.example.sirh.service.holidays.WorkingDaysCalculator;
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
public class CongeAbsenceServiceTest {

    @Mock
    private CongeAbsenceRepository repository;

    @Mock
    private CongeAbsenceMapper mapper;

    @Mock
    private WorkingDaysCalculator workingDaysCalculator;

    @InjectMocks
    private CongeAbsenceServiceImpl service;

    private CongeAbsence entity;
    private CongeAbsenceDto dto;
    private CongeAbsenceCreateUpdateRequest request;

    @BeforeEach
    void setUp() {
        entity = new CongeAbsence();
        entity.setId(1L);
        entity.setDateDebut(LocalDate.now());
        entity.setDateFin(LocalDate.now().plusDays(5));
        entity.setDuree(5);

        dto = new CongeAbsenceDto();
        dto.setId(1L);
        dto.setDuree(5);

        request = new CongeAbsenceCreateUpdateRequest();
        request.setDateDebut(LocalDate.now());
        request.setDateFin(LocalDate.now().plusDays(5));
    }

    @Test
    void shouldFindByIdSuccessfully() {
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(mapper.toDto(entity)).thenReturn(dto);

        CongeAbsenceDto result = service.findById(1L);

        assertNotNull(result);
        assertEquals(5, result.getDuree());
        verify(repository, times(1)).findById(1L);
    }

    @Test
    void shouldThrowExceptionWhenFindByIdNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> service.findById(99L)
        );

        assertEquals("CongeAbsence not found with id=99", exception.getMessage());
    }

    @Test
    void shouldCreateSuccessfully() {
        when(mapper.toEntity(request)).thenReturn(entity);
        when(workingDaysCalculator.calculateWorkingDays(any(), any())).thenReturn(5);
        when(repository.save(any(CongeAbsence.class))).thenReturn(entity);
        when(mapper.toDto(entity)).thenReturn(dto);

        CongeAbsenceDto result = service.create(request);

        assertNotNull(result);
        assertEquals(5, result.getDuree());
        verify(repository, times(1)).save(any(CongeAbsence.class));
    }

    @Test
    void shouldUpdateSuccessfully() {
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        doNothing().when(mapper).updateEntityFromRequest(request, entity);
        when(workingDaysCalculator.calculateWorkingDays(any(), any())).thenReturn(5);
        when(repository.save(any(CongeAbsence.class))).thenReturn(entity);
        when(mapper.toDto(entity)).thenReturn(dto);

        CongeAbsenceDto result = service.update(1L, request);

        assertNotNull(result);
        assertEquals(5, result.getDuree());
        verify(repository, times(1)).save(any(CongeAbsence.class));
    }

    @Test
    void shouldDeleteSuccessfully() {
        when(repository.existsById(1L)).thenReturn(true);
        doNothing().when(repository).deleteById(1L);

        service.delete(1L);

        verify(repository, times(1)).deleteById(1L);
    }
}
