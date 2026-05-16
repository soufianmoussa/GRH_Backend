package com.example.sirh.modules.diplomas.service;


import com.example.sirh.modules.diplomas.service.impl.TypeEtablissementServiceImpl;
import com.example.sirh.modules.diplomas.dto.TypeEtablissementCreateUpdateRequest;
import com.example.sirh.modules.diplomas.dto.TypeEtablissementDto;
import com.example.sirh.modules.diplomas.entity.TypeEtablissementEntity;
import com.example.sirh.shared.exception.ResourceNotFoundException;
import com.example.sirh.modules.diplomas.mapper.TypeEtablissementMapper;
import com.example.sirh.modules.diplomas.repository.TypeEtablissementRepository;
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
public class TypeEtablissementServiceTest {

    @Mock
    private TypeEtablissementRepository repository;

    @Mock
    private TypeEtablissementMapper mapper;

    @InjectMocks
    private TypeEtablissementServiceImpl service;

    private TypeEtablissementEntity entity;
    private TypeEtablissementCreateUpdateRequest request;
    private TypeEtablissementDto dto;

    @BeforeEach
    void setUp() {
        entity = new TypeEtablissementEntity();
        entity.setId(1L);
        entity.setLibelle("TestType");

        request = new TypeEtablissementCreateUpdateRequest();
        request.setLibelle("TestType");

        dto = new TypeEtablissementDto();
        dto.setId(1L);
        dto.setLibelle("TestType");
    }

    @Test
    void shouldFindByIdSuccessfully() {
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(mapper.toDto(entity)).thenReturn(dto);

        TypeEtablissementDto result = service.findById(1L);

        assertNotNull(result);
        assertEquals("TestType", result.getLibelle());
        verify(repository, times(1)).findById(1L);
    }

    @Test
    void shouldThrowExceptionWhenFindByIdNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> service.findById(99L)
        );

        assertEquals("Type Etablissement not found id=99", exception.getMessage());
    }

    @Test
    void shouldCreateSuccessfully() {
        when(mapper.toEntity(request)).thenReturn(entity);
        when(repository.save(any(TypeEtablissementEntity.class))).thenReturn(entity);
        when(mapper.toDto(entity)).thenReturn(dto);

        TypeEtablissementDto result = service.create(request);

        assertNotNull(result);
        assertEquals("TestType", result.getLibelle());
        verify(repository, times(1)).save(any(TypeEtablissementEntity.class));
    }

    @Test
    void shouldDeleteSuccessfully() {
        when(repository.existsById(1L)).thenReturn(true);
        doNothing().when(repository).deleteById(1L);

        service.delete(1L);

        verify(repository, times(1)).deleteById(1L);
    }
}

