package com.example.sirh.modules.reference.service;

import com.example.sirh.modules.reference.dto.DistinctionHonorifiqueDto;
import com.example.sirh.modules.reference.entity.DistinctionHonorifique;
import com.example.sirh.shared.exception.ResourceNotFoundException;
import com.example.sirh.modules.reference.mapper.DistinctionHonorifiqueMapper;
import com.example.sirh.modules.reference.repository.DistinctionHonorifiqueRepository;
import com.example.sirh.modules.reference.service.impl.DistinctionHonorifiqueServiceImpl;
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
public class DistinctionHonorifiqueServiceTest {

    @Mock
    private DistinctionHonorifiqueRepository repository;

    @Mock
    private DistinctionHonorifiqueMapper mapper;

    @InjectMocks
    private DistinctionHonorifiqueServiceImpl service;

    private DistinctionHonorifique entity;
    private DistinctionHonorifiqueDto dto;

    @BeforeEach
    void setUp() {
        entity = new DistinctionHonorifique();
        entity.setId(1L);
        entity.setMatricule("MAT123");
        entity.setDistinction("Test Distinction");

        dto = new DistinctionHonorifiqueDto();
        dto.setId(1L);
        dto.setMatricule("MAT123");
        dto.setDistinction("Test Distinction");
    }

    @Test
    void shouldFindByIdSuccessfully() {
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(mapper.toDto(entity)).thenReturn(dto);

        DistinctionHonorifiqueDto result = service.findById(1L);

        assertNotNull(result);
        assertEquals("Test Distinction", result.getDistinction());
        verify(repository, times(1)).findById(1L);
    }

    @Test
    void shouldThrowExceptionWhenFindByIdNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> service.findById(99L)
        );

        assertEquals("Distinction not found", exception.getMessage());
    }

    @Test
    void shouldCreateSuccessfully() {
        when(mapper.toEntity(dto)).thenReturn(entity);
        when(repository.save(any(DistinctionHonorifique.class))).thenReturn(entity);
        when(mapper.toDto(entity)).thenReturn(dto);

        DistinctionHonorifiqueDto result = service.save(dto);

        assertNotNull(result);
        assertEquals("Test Distinction", result.getDistinction());
        verify(repository, times(1)).save(any(DistinctionHonorifique.class));
    }

    @Test
    void shouldUpdateSuccessfully() {
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(repository.save(any(DistinctionHonorifique.class))).thenReturn(entity);
        when(mapper.toDto(entity)).thenReturn(dto);

        DistinctionHonorifiqueDto result = service.update(1L, dto);

        assertNotNull(result);
        assertEquals("Test Distinction", result.getDistinction());
        verify(repository, times(1)).save(any(DistinctionHonorifique.class));
    }

    @Test
    void shouldThrowExceptionWhenUpdateNotFound() {
        when(repository.findById(1L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> service.update(1L, dto)
        );

        assertEquals("Distinction not found", exception.getMessage());
    }

    @Test
    void shouldDeleteSuccessfully() {
        when(repository.existsById(1L)).thenReturn(true);
        doNothing().when(repository).deleteById(1L);

        service.delete(1L);

        verify(repository, times(1)).deleteById(1L);
    }
}
