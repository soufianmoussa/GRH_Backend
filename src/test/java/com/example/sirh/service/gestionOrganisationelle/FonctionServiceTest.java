package com.example.sirh.service.gestionOrganisationelle;

import com.example.sirh.dto.gestionOrganisationelle.FonctionCreateUpdateRequest;
import com.example.sirh.dto.gestionOrganisationelle.FonctionDto;
import com.example.sirh.entity.gestionOrganisationelle.FonctionEntity;
import com.example.sirh.exception.ResourceNotFoundException;
import com.example.sirh.mapper.gestionOrganisationelle.FonctionMapper;
import com.example.sirh.repository.gestionOrganisationelle.FonctionRepository;
import com.example.sirh.service.gestionOrganisationelle.impl.FonctionServiceImpl;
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
public class FonctionServiceTest {

    @Mock
    private FonctionRepository repository;

    @Mock
    private FonctionMapper mapper;

    @InjectMocks
    private FonctionServiceImpl service;

    private FonctionEntity entity;
    private FonctionCreateUpdateRequest request;
    private FonctionDto dto;

    @BeforeEach
    void setUp() {
        entity = new FonctionEntity();
        entity.setId(1L);
        entity.setCode("F01");
        entity.setLibelle("Fonction Test");

        request = new FonctionCreateUpdateRequest();
        request.setCode("F01");
        request.setLibelle("Fonction Test");

        dto = new FonctionDto();
        dto.setId(1L);
        dto.setCode("F01");
        dto.setLibelle("Fonction Test");
    }

    @Test
    void shouldFindByIdSuccessfully() {
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(mapper.toDto(entity)).thenReturn(dto);

        FonctionDto result = service.findById(1L);

        assertNotNull(result);
        assertEquals("F01", result.getCode());
        verify(repository, times(1)).findById(1L);
    }

    @Test
    void shouldThrowExceptionWhenFindByIdNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> service.findById(99L)
        );

        assertEquals("Fonction not found id=99", exception.getMessage());
    }

    @Test
    void shouldCreateSuccessfully() {
        when(mapper.toEntity(request)).thenReturn(entity);
        when(repository.save(any(FonctionEntity.class))).thenReturn(entity);
        when(mapper.toDto(entity)).thenReturn(dto);

        FonctionDto result = service.create(request);

        assertNotNull(result);
        assertEquals("F01", result.getCode());
        verify(repository, times(1)).save(any(FonctionEntity.class));
    }

    @Test
    void shouldUpdateSuccessfully() {
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        doNothing().when(mapper).updateEntity(any(FonctionCreateUpdateRequest.class), any(FonctionEntity.class));
        when(repository.save(any(FonctionEntity.class))).thenReturn(entity);
        when(mapper.toDto(entity)).thenReturn(dto);

        FonctionDto result = service.update(1L, request);

        assertNotNull(result);
        assertEquals("F01", result.getCode());
        verify(repository, times(1)).save(any(FonctionEntity.class));
    }

    @Test
    void shouldThrowExceptionWhenUpdateNotFound() {
        when(repository.findById(1L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> service.update(1L, request)
        );

        assertEquals("Fonction not found id=1", exception.getMessage());
    }

    @Test
    void shouldDeleteSuccessfully() {
        when(repository.existsById(1L)).thenReturn(true);
        doNothing().when(repository).deleteById(1L);

        service.delete(1L);

        verify(repository, times(1)).deleteById(1L);
    }
}
