package com.example.sirh.modules.diplomas.service;


import com.example.sirh.modules.diplomas.service.impl.EtablissementServiceImpl;
import com.example.sirh.modules.diplomas.dto.EtablissementCreateUpdateRequest;
import com.example.sirh.modules.diplomas.dto.EtablissementDto;
import com.example.sirh.modules.diplomas.entity.EtablissementEntity;
import com.example.sirh.shared.exception.ResourceNotFoundException;
import com.example.sirh.modules.diplomas.mapper.EtablissementMapper;
import com.example.sirh.modules.diplomas.repository.EtablissementRepository;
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
public class EtablissementServiceTest {

    @Mock
    private EtablissementRepository repository;

    @Mock
    private EtablissementMapper mapper;

    @InjectMocks
    private EtablissementServiceImpl service;

    private EtablissementEntity entity;
    private EtablissementCreateUpdateRequest request;
    private EtablissementDto dto;

    @BeforeEach
    void setUp() {
        entity = new EtablissementEntity();
        entity.setId(1L);
        entity.setLibelle("TestEtab");

        request = new EtablissementCreateUpdateRequest();
        request.setLibelle("TestEtab");

        dto = new EtablissementDto();
        dto.setId(1L);
        dto.setLibelle("TestEtab");
    }

    @Test
    void shouldFindByIdSuccessfully() {
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(mapper.toDto(entity)).thenReturn(dto);

        EtablissementDto result = service.findById(1L);

        assertNotNull(result);
        assertEquals("TestEtab", result.getLibelle());
        verify(repository, times(1)).findById(1L);
    }

    @Test
    void shouldThrowExceptionWhenFindByIdNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> service.findById(99L)
        );

        assertEquals("Etablissement not found id=99", exception.getMessage());
    }

    @Test
    void shouldCreateSuccessfully() {
        when(mapper.toEntity(request)).thenReturn(entity);
        when(repository.save(any(EtablissementEntity.class))).thenReturn(entity);
        when(mapper.toDto(entity)).thenReturn(dto);

        EtablissementDto result = service.create(request);

        assertNotNull(result);
        assertEquals("TestEtab", result.getLibelle());
        verify(repository, times(1)).save(any(EtablissementEntity.class));
    }

    @Test
    void shouldDeleteSuccessfully() {
        when(repository.existsById(1L)).thenReturn(true);
        doNothing().when(repository).deleteById(1L);

        service.delete(1L);

        verify(repository, times(1)).deleteById(1L);
    }
}

