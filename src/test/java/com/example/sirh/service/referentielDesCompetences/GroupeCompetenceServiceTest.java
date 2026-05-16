package com.example.sirh.service.referentielDesCompetences;


import com.example.sirh.service.referentielDesCompetences.impl.GroupeCompetenceServiceImpl;
import com.example.sirh.dto.referentielDesCompetences.GroupeCompetenceCreateUpdateRequest;
import com.example.sirh.dto.referentielDesCompetences.GroupeCompetenceDto;
import com.example.sirh.entity.referentielDesCompetences.GroupeCompetenceEntity;
import com.example.sirh.exception.ConflictException;
import com.example.sirh.exception.ResourceNotFoundException;
import com.example.sirh.mapper.referentielDesCompetences.GroupeCompetenceMapper;
import com.example.sirh.repository.referentielDesCompetences.GroupeCompetenceRepository;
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
public class GroupeCompetenceServiceTest {

    @Mock
    private GroupeCompetenceRepository repository;

    @Mock
    private GroupeCompetenceMapper mapper;

    @InjectMocks
    private GroupeCompetenceServiceImpl service;

    private GroupeCompetenceEntity entity;
    private GroupeCompetenceCreateUpdateRequest request;
    private GroupeCompetenceDto dto;

    @BeforeEach
    void setUp() {
        entity = new GroupeCompetenceEntity();
        entity.setId(1L);
        entity.setName("IT");

        request = new GroupeCompetenceCreateUpdateRequest();
        request.setName("IT");

        dto = new GroupeCompetenceDto();
        dto.setId(1L);
        dto.setName("IT");
    }

    @Test
    void shouldFindByIdSuccessfully() {
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(mapper.toDto(entity)).thenReturn(dto);

        GroupeCompetenceDto result = service.findById(1L);

        assertNotNull(result);
        assertEquals("IT", result.getName());
        verify(repository, times(1)).findById(1L);
    }

    @Test
    void shouldThrowExceptionWhenFindByIdNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> service.findById(99L)
        );

        assertEquals("GroupeCompetence not found id=99", exception.getMessage());
    }

    @Test
    void shouldCreateSuccessfully() {
        when(repository.existsByNameIgnoreCase("IT")).thenReturn(false);
        when(mapper.toEntity(request)).thenReturn(entity);
        when(repository.save(any(GroupeCompetenceEntity.class))).thenReturn(entity);
        when(mapper.toDto(entity)).thenReturn(dto);

        GroupeCompetenceDto result = service.create(request);

        assertNotNull(result);
        assertEquals("IT", result.getName());
        verify(repository, times(1)).save(any(GroupeCompetenceEntity.class));
    }

    @Test
    void shouldThrowConflictExceptionWhenCreateWithExistingName() {
        when(repository.existsByNameIgnoreCase("IT")).thenReturn(true);

        ConflictException exception = assertThrows(
                ConflictException.class,
                () -> service.create(request)
        );

        assertEquals("Groupe déjà existant : IT", exception.getMessage());
    }

    @Test
    void shouldUpdateSuccessfully() {
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(repository.save(any(GroupeCompetenceEntity.class))).thenReturn(entity);
        when(mapper.toDto(entity)).thenReturn(dto);
        doNothing().when(mapper).updateEntityFromRequest(any(GroupeCompetenceCreateUpdateRequest.class), any(GroupeCompetenceEntity.class));

        GroupeCompetenceDto result = service.update(1L, request);

        assertNotNull(result);
        assertEquals("IT", result.getName());
        verify(repository, times(1)).save(any(GroupeCompetenceEntity.class));
    }

    @Test
    void shouldDeleteSuccessfully() {
        when(repository.existsById(1L)).thenReturn(true);
        doNothing().when(repository).deleteById(1L);

        service.delete(1L);

        verify(repository, times(1)).deleteById(1L);
    }
}

