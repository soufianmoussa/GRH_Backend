package com.example.sirh.modules.diplomas.service;


import com.example.sirh.modules.diplomas.service.impl.NiveauDiplomeServiceImpl;
import com.example.sirh.modules.diplomas.dto.NiveauDiplomeCreateUpdateRequest;
import com.example.sirh.modules.diplomas.dto.NiveauDiplomeDto;
import com.example.sirh.modules.diplomas.entity.NiveauDiplomeEntity;
import com.example.sirh.shared.exception.ResourceNotFoundException;
import com.example.sirh.modules.diplomas.mapper.NiveauDiplomeMapper;
import com.example.sirh.modules.diplomas.repository.NiveauDiplomeRepository;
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
public class NiveauDiplomeServiceTest {

    @Mock
    private NiveauDiplomeRepository repository;

    @Mock
    private NiveauDiplomeMapper mapper;

    @InjectMocks
    private NiveauDiplomeServiceImpl service;

    private NiveauDiplomeEntity entity;
    private NiveauDiplomeCreateUpdateRequest request;
    private NiveauDiplomeDto dto;

    @BeforeEach
    void setUp() {
        entity = new NiveauDiplomeEntity();
        entity.setId(1L);
        entity.setLibelle("TestNiveau");

        request = new NiveauDiplomeCreateUpdateRequest();
        request.setLibelle("TestNiveau");

        dto = new NiveauDiplomeDto();
        dto.setId(1L);
        dto.setLibelle("TestNiveau");
    }

    @Test
    void shouldFindByIdSuccessfully() {
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(mapper.toDto(entity)).thenReturn(dto);

        NiveauDiplomeDto result = service.findById(1L);

        assertNotNull(result);
        assertEquals("TestNiveau", result.getLibelle());
        verify(repository, times(1)).findById(1L);
    }

    @Test
    void shouldThrowExceptionWhenFindByIdNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> service.findById(99L)
        );

        assertEquals("Niveau Diplome not found id=99", exception.getMessage());
    }

    @Test
    void shouldCreateSuccessfully() {
        when(mapper.toEntity(request)).thenReturn(entity);
        when(repository.save(any(NiveauDiplomeEntity.class))).thenReturn(entity);
        when(mapper.toDto(entity)).thenReturn(dto);

        NiveauDiplomeDto result = service.create(request);

        assertNotNull(result);
        assertEquals("TestNiveau", result.getLibelle());
        verify(repository, times(1)).save(any(NiveauDiplomeEntity.class));
    }

    @Test
    void shouldDeleteSuccessfully() {
        when(repository.existsById(1L)).thenReturn(true);
        doNothing().when(repository).deleteById(1L);

        service.delete(1L);

        verify(repository, times(1)).deleteById(1L);
    }
}

