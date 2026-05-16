package com.example.sirh.modules.organization.service;

import com.example.sirh.modules.organization.dto.HistoriqueAffectationCreateUpdateRequest;
import com.example.sirh.modules.organization.dto.HistoriqueAffectationDto;
import com.example.sirh.modules.organization.entity.HistoriqueAffectationEntity;
import com.example.sirh.shared.exception.BadRequestException;
import com.example.sirh.shared.exception.ResourceNotFoundException;
import com.example.sirh.modules.organization.mapper.HistoriqueAffectationMapper;
import com.example.sirh.modules.organization.repository.HistoriqueAffectationRepository;
import com.example.sirh.modules.organization.service.impl.HistoriqueAffectationServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class HistoriqueAffectationServiceTest {

    @Mock
    private HistoriqueAffectationRepository repository;

    @Mock
    private HistoriqueAffectationMapper mapper;

    @InjectMocks
    private HistoriqueAffectationServiceImpl service;

    private HistoriqueAffectationEntity entity;
    private HistoriqueAffectationDto dto;
    private HistoriqueAffectationCreateUpdateRequest request;

    @BeforeEach
    void setUp() {
        entity = new HistoriqueAffectationEntity();
        entity.setId(1L);
        entity.setMatricule("12345");
        entity.setDateEffet(LocalDate.of(2024, 1, 1));

        dto = new HistoriqueAffectationDto();
        dto.setId(1L);
        dto.setMatricule("12345");
        dto.setDateEffet(LocalDate.of(2024, 1, 1));

        request = new HistoriqueAffectationCreateUpdateRequest();
        request.setMatricule("12345");
        request.setDateEffet(LocalDate.of(2024, 1, 1));
    }

    @Test
    void shouldFindByIdSuccessfully() {
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(mapper.toDto(entity)).thenReturn(dto);

        HistoriqueAffectationDto result = service.findById(1L);

        assertNotNull(result);
        assertEquals("12345", result.getMatricule());
        verify(repository, times(1)).findById(1L);
    }

    @Test
    void shouldThrowExceptionWhenFindByIdNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> service.findById(99L)
        );

        assertEquals("HistoriqueAffectation not found id=99", exception.getMessage());
    }

    @Test
    void shouldCreateSuccessfully() {
        when(repository.existsByMatriculeIgnoreCaseAndDateEffet("12345", LocalDate.of(2024, 1, 1))).thenReturn(false);
        when(mapper.toEntity(request)).thenReturn(entity);
        when(repository.save(any(HistoriqueAffectationEntity.class))).thenReturn(entity);
        when(mapper.toDto(entity)).thenReturn(dto);

        HistoriqueAffectationDto result = service.create(request);

        assertNotNull(result);
        assertEquals("12345", result.getMatricule());
        verify(repository, times(1)).save(any(HistoriqueAffectationEntity.class));
    }

    @Test
    void shouldThrowBadRequestWhenCreatingDuplicate() {
        when(repository.existsByMatriculeIgnoreCaseAndDateEffet("12345", LocalDate.of(2024, 1, 1))).thenReturn(true);

        BadRequestException exception = assertThrows(
                BadRequestException.class,
                () -> service.create(request)
        );

        assertEquals("Historique déjà existant pour ce matricule et cette date d'effet", exception.getMessage());
    }

    @Test
    void shouldUpdateSuccessfully() {
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        doNothing().when(mapper).updateEntityFromRequest(request, entity);
        when(repository.save(any(HistoriqueAffectationEntity.class))).thenReturn(entity);
        when(mapper.toDto(entity)).thenReturn(dto);

        HistoriqueAffectationDto result = service.update(1L, request);

        assertNotNull(result);
        assertEquals("12345", result.getMatricule());
        verify(repository, times(1)).save(any(HistoriqueAffectationEntity.class));
    }

    @Test
    void shouldDeleteSuccessfully() {
        when(repository.existsById(1L)).thenReturn(true);
        doNothing().when(repository).deleteById(1L);

        service.delete(1L);

        verify(repository, times(1)).deleteById(1L);
    }
}
