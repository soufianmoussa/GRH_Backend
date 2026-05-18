package com.example.sirh.modules.leave.service;

import com.example.sirh.modules.leave.dto.JourFerieCreateUpdateRequest;
import com.example.sirh.modules.leave.dto.JourFerieDto;
import com.example.sirh.modules.leave.entity.JourFerie;
import com.example.sirh.shared.exception.ConflictException;
import com.example.sirh.shared.exception.ResourceNotFoundException;
import com.example.sirh.modules.leave.mapper.JourFerieMapper;
import com.example.sirh.modules.leave.repository.JourFerieRepository;
import com.example.sirh.modules.leave.service.impl.JourFerieServiceImpl;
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
public class JourFerieServiceTest {

    @Mock
    private JourFerieRepository repository;

    @Mock
    private JourFerieMapper mapper;

    @Mock
    private PublicHolidayService publicHolidayService;

    @InjectMocks
    private JourFerieServiceImpl service;

    private JourFerie entity;
    private JourFerieDto dto;
    private JourFerieCreateUpdateRequest request;

    @BeforeEach
    void setUp() {
        entity = new JourFerie();
        entity.setId(1L);
        entity.setDate(LocalDate.of(2024, 1, 1));
        entity.setLabel("Nouvel An");

        dto = new JourFerieDto();
        dto.setId(1L);
        dto.setLabel("Nouvel An");

        request = new JourFerieCreateUpdateRequest();
        request.setDate(LocalDate.of(2024, 1, 1));
        request.setLabel("Nouvel An");
    }

    @Test
    void shouldFindByIdSuccessfully() {
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(mapper.toDto(entity)).thenReturn(dto);

        JourFerieDto result = service.findById(1L);

        assertNotNull(result);
        assertEquals("Nouvel An", result.getLabel());
        verify(repository, times(1)).findById(1L);
    }

    @Test
    void shouldThrowExceptionWhenFindByIdNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> service.findById(99L)
        );

        assertEquals("Jour férié introuvable, id=99", exception.getMessage());
    }

    @Test
    void shouldCreateSuccessfully() {
        when(repository.existsByDate(LocalDate.of(2024, 1, 1))).thenReturn(false);
        when(mapper.toEntity(request)).thenReturn(entity);
        when(repository.save(any(JourFerie.class))).thenReturn(entity);
        when(mapper.toDto(entity)).thenReturn(dto);
        doNothing().when(publicHolidayService).clearCache(2024);

        JourFerieDto result = service.create(request);

        assertNotNull(result);
        assertEquals("Nouvel An", result.getLabel());
        verify(repository, times(1)).save(any(JourFerie.class));
        verify(publicHolidayService, times(1)).clearCache(2024);
    }

    @Test
    void shouldThrowConflictWhenCreatingDuplicateDate() {
        when(repository.existsByDate(LocalDate.of(2024, 1, 1))).thenReturn(true);

        ConflictException exception = assertThrows(
                ConflictException.class,
                () -> service.create(request)
        );

        assertEquals("Un jour férié existe déjà pour la date 2024-01-01", exception.getMessage());
    }

    @Test
    void shouldUpdateSuccessfully() {
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        doNothing().when(mapper).updateEntityFromRequest(request, entity);
        when(repository.save(any(JourFerie.class))).thenReturn(entity);
        when(mapper.toDto(entity)).thenReturn(dto);
        doNothing().when(publicHolidayService).clearCache(2024);

        JourFerieDto result = service.update(1L, request);

        assertNotNull(result);
        assertEquals("Nouvel An", result.getLabel());
        verify(repository, times(1)).save(any(JourFerie.class));
    }

    @Test
    void shouldDeleteSuccessfully() {
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        doNothing().when(repository).delete(entity);
        doNothing().when(publicHolidayService).clearCache(2024);

        service.delete(1L);

        verify(repository, times(1)).delete(entity);
        verify(publicHolidayService, times(1)).clearCache(2024);
    }
}
