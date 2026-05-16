package com.example.sirh.modules.reference.service;

import com.example.sirh.modules.reference.dto.FamilleProfessionnelleCreateUpdateRequest;
import com.example.sirh.modules.reference.dto.FamilleProfessionnelleDto;
import com.example.sirh.modules.reference.entity.FamilleProfessionnelleEntity;
import com.example.sirh.shared.exception.ResourceNotFoundException;
import com.example.sirh.modules.reference.mapper.FamilleProfessionnelleMapper;
import com.example.sirh.modules.reference.repository.FamilleProfessionnelleRepository;
import com.example.sirh.modules.reference.service.impl.FamilleProfessionnelleServiceImpl;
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
public class FamilleProfessionnelleServiceTest {

    @Mock
    private FamilleProfessionnelleRepository repository;

    @Mock
    private FamilleProfessionnelleMapper mapper;

    @InjectMocks
    private FamilleProfessionnelleServiceImpl service;

    private FamilleProfessionnelleEntity entity;
    private FamilleProfessionnelleDto dto;
    private FamilleProfessionnelleCreateUpdateRequest request;

    @BeforeEach
    void setUp() {
        entity = new FamilleProfessionnelleEntity();
        entity.setId(1L);
        entity.setFamille("Informatique");

        dto = new FamilleProfessionnelleDto();
        dto.setId(1L);
        dto.setFamille("Informatique");

        request = new FamilleProfessionnelleCreateUpdateRequest();
        request.setFamille("Informatique");
    }

    @Test
    void shouldFindByIdSuccessfully() {
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(mapper.toDto(entity)).thenReturn(dto);

        FamilleProfessionnelleDto result = service.findById(1L);

        assertNotNull(result);
        assertEquals("Informatique", result.getFamille());
        verify(repository, times(1)).findById(1L);
    }

    @Test
    void shouldThrowExceptionWhenFindByIdNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> service.findById(99L)
        );

        assertEquals("FamilleProfessionnelle not found id=99", exception.getMessage());
    }

    @Test
    void shouldCreateSuccessfully() {
        when(repository.existsByFamilleIgnoreCase("Informatique")).thenReturn(false);
        when(mapper.toEntity(request)).thenReturn(entity);
        when(repository.save(any(FamilleProfessionnelleEntity.class))).thenReturn(entity);
        when(mapper.toDto(entity)).thenReturn(dto);

        FamilleProfessionnelleDto result = service.create(request);

        assertNotNull(result);
        assertEquals("Informatique", result.getFamille());
        verify(repository, times(1)).save(any(FamilleProfessionnelleEntity.class));
    }

    @Test
    void shouldUpdateSuccessfully() {
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        doNothing().when(mapper).updateEntityFromRequest(request, entity);
        when(repository.save(any(FamilleProfessionnelleEntity.class))).thenReturn(entity);
        when(mapper.toDto(entity)).thenReturn(dto);

        FamilleProfessionnelleDto result = service.update(1L, request);

        assertNotNull(result);
        assertEquals("Informatique", result.getFamille());
        verify(repository, times(1)).save(any(FamilleProfessionnelleEntity.class));
    }

    @Test
    void shouldDeleteSuccessfully() {
        when(repository.existsById(1L)).thenReturn(true);
        doNothing().when(repository).deleteById(1L);

        service.delete(1L);

        verify(repository, times(1)).deleteById(1L);
    }
}
