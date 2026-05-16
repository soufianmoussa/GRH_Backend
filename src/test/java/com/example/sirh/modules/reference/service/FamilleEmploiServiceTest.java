package com.example.sirh.modules.reference.service;

import com.example.sirh.modules.reference.dto.FamilleEmploiCreateUpdateRequest;
import com.example.sirh.modules.reference.dto.FamilleEmploiDto;
import com.example.sirh.modules.reference.entity.FamilleEmploiEntity;
import com.example.sirh.shared.exception.ResourceNotFoundException;
import com.example.sirh.modules.reference.mapper.FamilleEmploiMapper;
import com.example.sirh.modules.reference.repository.FamilleEmploiRepository;
import com.example.sirh.modules.reference.service.impl.FamilleEmploiServiceImpl;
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
public class FamilleEmploiServiceTest {

    @Mock
    private FamilleEmploiRepository repository;

    @Mock
    private FamilleEmploiMapper mapper;

    @InjectMocks
    private FamilleEmploiServiceImpl service;

    private FamilleEmploiEntity entity;
    private FamilleEmploiDto dto;
    private FamilleEmploiCreateUpdateRequest request;

    @BeforeEach
    void setUp() {
        entity = new FamilleEmploiEntity();
        entity.setId(1L);
        entity.setFamillesEmploi("Informatique");

        dto = new FamilleEmploiDto();
        dto.setId(1L);
        dto.setFamillesEmploi("Informatique");

        request = new FamilleEmploiCreateUpdateRequest();
        request.setFamillesEmploi("Informatique");
    }

    @Test
    void shouldFindByIdSuccessfully() {
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(mapper.toDto(entity)).thenReturn(dto);

        FamilleEmploiDto result = service.findById(1L);

        assertNotNull(result);
        assertEquals("Informatique", result.getFamillesEmploi());
        verify(repository, times(1)).findById(1L);
    }

    @Test
    void shouldThrowExceptionWhenFindByIdNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> service.findById(99L)
        );

        assertEquals("FamilleEmploi not found id=99", exception.getMessage());
    }

    @Test
    void shouldCreateSuccessfully() {
        when(repository.existsByFamillesEmploiIgnoreCase("Informatique")).thenReturn(false);
        when(mapper.toEntity(request)).thenReturn(entity);
        when(repository.save(any(FamilleEmploiEntity.class))).thenReturn(entity);
        when(mapper.toDto(entity)).thenReturn(dto);

        FamilleEmploiDto result = service.create(request);

        assertNotNull(result);
        assertEquals("Informatique", result.getFamillesEmploi());
        verify(repository, times(1)).save(any(FamilleEmploiEntity.class));
    }

    @Test
    void shouldUpdateSuccessfully() {
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        doNothing().when(mapper).updateEntityFromRequest(request, entity);
        when(repository.save(any(FamilleEmploiEntity.class))).thenReturn(entity);
        when(mapper.toDto(entity)).thenReturn(dto);

        FamilleEmploiDto result = service.update(1L, request);

        assertNotNull(result);
        assertEquals("Informatique", result.getFamillesEmploi());
        verify(repository, times(1)).save(any(FamilleEmploiEntity.class));
    }

    @Test
    void shouldDeleteSuccessfully() {
        when(repository.existsById(1L)).thenReturn(true);
        doNothing().when(repository).deleteById(1L);

        service.delete(1L);

        verify(repository, times(1)).deleteById(1L);
    }
}
