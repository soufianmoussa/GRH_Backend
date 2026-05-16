package com.example.sirh.service.caisseRetraite;

import com.example.sirh.dto.caisseRetraite.CaisseRetraiteDto;
import com.example.sirh.entity.caisseRetraite.CaisseRetraite;
import com.example.sirh.exception.ResourceNotFoundException;
import com.example.sirh.mapper.caisseRetraite.CaisseRetraiteMapper;
import com.example.sirh.repository.caisseRetraite.CaisseRetraiteRepository;
import com.example.sirh.service.caisseRetraite.impl.CaisseRetraiteServiceImpl;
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
public class CaisseRetraiteServiceTest {

    @Mock
    private CaisseRetraiteRepository repository;

    @Mock
    private CaisseRetraiteMapper mapper;

    @InjectMocks
    private CaisseRetraiteServiceImpl service;

    private CaisseRetraite entity;
    private CaisseRetraiteDto dto;

    @BeforeEach
    void setUp() {
        entity = new CaisseRetraite();
        entity.setId(1L);
        entity.setMatricule("MAT123");
        entity.setCaisseCotisation("Caisse Test");

        dto = new CaisseRetraiteDto();
        dto.setId(1L);
        dto.setMatricule("MAT123");
        dto.setCaisseCotisation("Caisse Test");
    }

    @Test
    void shouldFindByIdSuccessfully() {
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(mapper.toDto(entity)).thenReturn(dto);

        CaisseRetraiteDto result = service.findById(1L);

        assertNotNull(result);
        assertEquals("Caisse Test", result.getCaisseCotisation());
        verify(repository, times(1)).findById(1L);
    }

    @Test
    void shouldThrowExceptionWhenFindByIdNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> service.findById(99L)
        );

        assertEquals("Caisse not found", exception.getMessage());
    }

    @Test
    void shouldCreateSuccessfully() {
        when(repository.existsByMatricule("MAT123")).thenReturn(false);
        when(mapper.toEntity(dto)).thenReturn(entity);
        when(repository.save(any(CaisseRetraite.class))).thenReturn(entity);
        when(mapper.toDto(entity)).thenReturn(dto);

        CaisseRetraiteDto result = service.save(dto);

        assertNotNull(result);
        assertEquals("Caisse Test", result.getCaisseCotisation());
        verify(repository, times(1)).save(any(CaisseRetraite.class));
    }

    @Test
    void shouldUpdateSuccessfully() {
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(repository.save(any(CaisseRetraite.class))).thenReturn(entity);
        when(mapper.toDto(entity)).thenReturn(dto);

        CaisseRetraiteDto result = service.update(1L, dto);

        assertNotNull(result);
        assertEquals("Caisse Test", result.getCaisseCotisation());
        verify(repository, times(1)).save(any(CaisseRetraite.class));
    }

    @Test
    void shouldThrowExceptionWhenUpdateNotFound() {
        when(repository.findById(1L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> service.update(1L, dto)
        );

        assertEquals("Caisse not found", exception.getMessage());
    }

    @Test
    void shouldDeleteSuccessfully() {
        when(repository.existsById(1L)).thenReturn(true);
        doNothing().when(repository).deleteById(1L);

        service.delete(1L);

        verify(repository, times(1)).deleteById(1L);
    }
}
