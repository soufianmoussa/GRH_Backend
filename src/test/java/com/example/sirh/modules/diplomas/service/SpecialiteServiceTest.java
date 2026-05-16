package com.example.sirh.modules.diplomas.service;


import com.example.sirh.modules.diplomas.service.impl.SpecialiteServiceImpl;
import com.example.sirh.modules.diplomas.dto.SpecialiteCreateUpdateRequest;
import com.example.sirh.modules.diplomas.dto.SpecialiteDto;
import com.example.sirh.modules.diplomas.entity.SpecialiteEntity;
import com.example.sirh.shared.exception.ResourceNotFoundException;
import com.example.sirh.modules.diplomas.mapper.SpecialiteMapper;
import com.example.sirh.modules.diplomas.repository.SpecialiteRepository;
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
public class SpecialiteServiceTest {

    @Mock
    private SpecialiteRepository repository;

    @Mock
    private SpecialiteMapper mapper;

    @InjectMocks
    private SpecialiteServiceImpl service;

    private SpecialiteEntity entity;
    private SpecialiteCreateUpdateRequest request;
    private SpecialiteDto dto;

    @BeforeEach
    void setUp() {
        entity = new SpecialiteEntity();
        entity.setId(1L);
        entity.setLibelle("TestSpecialite");

        request = new SpecialiteCreateUpdateRequest();
        request.setLibelle("TestSpecialite");

        dto = new SpecialiteDto();
        dto.setId(1L);
        dto.setLibelle("TestSpecialite");
    }

    @Test
    void shouldFindByIdSuccessfully() {
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(mapper.toDto(entity)).thenReturn(dto);

        SpecialiteDto result = service.findById(1L);

        assertNotNull(result);
        assertEquals("TestSpecialite", result.getLibelle());
        verify(repository, times(1)).findById(1L);
    }

    @Test
    void shouldThrowExceptionWhenFindByIdNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> service.findById(99L)
        );

        assertEquals("Specialite not found id=99", exception.getMessage());
    }

    @Test
    void shouldCreateSuccessfully() {
        when(mapper.toEntity(request)).thenReturn(entity);
        when(repository.save(any(SpecialiteEntity.class))).thenReturn(entity);
        when(mapper.toDto(entity)).thenReturn(dto);

        SpecialiteDto result = service.create(request);

        assertNotNull(result);
        assertEquals("TestSpecialite", result.getLibelle());
        verify(repository, times(1)).save(any(SpecialiteEntity.class));
    }

    @Test
    void shouldDeleteSuccessfully() {
        when(repository.existsById(1L)).thenReturn(true);
        doNothing().when(repository).deleteById(1L);

        service.delete(1L);

        verify(repository, times(1)).deleteById(1L);
    }
}

