package com.example.sirh.service.DemandeAttestation;

import com.example.sirh.auth.service.ISecurityScopeService;
import com.example.sirh.dto.DemandeAttestation.DemandeAttestationCreateUpdateRequest;
import com.example.sirh.dto.DemandeAttestation.DemandeAttestationDto;
import com.example.sirh.entity.DemandeAttestation.DemandeAttestationEntity;
import com.example.sirh.exception.ResourceNotFoundException;
import com.example.sirh.mapper.DemandeAttestation.DemandeAttestationMapper;
import com.example.sirh.repository.DemandeAttestation.DemandeAttestationRepository;
import com.example.sirh.service.DemandeAttestation.impl.DemandeAttestationServiceImpl;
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
public class DemandeAttestationServiceTest {

    @Mock
    private DemandeAttestationRepository repository;

    @Mock
    private DemandeAttestationMapper mapper;

    @Mock
    private ISecurityScopeService scopeService;

    @InjectMocks
    private DemandeAttestationServiceImpl service;

    private DemandeAttestationEntity entity;
    private DemandeAttestationCreateUpdateRequest request;
    private DemandeAttestationDto dto;

    @BeforeEach
    void setUp() {
        entity = new DemandeAttestationEntity();
        entity.setId(1L);
        entity.setMatricule("12345");
        entity.setType("Travail");
        entity.setDateCreation(LocalDate.of(2023, 1, 1));

        request = new DemandeAttestationCreateUpdateRequest();
        request.setMatricule("12345");
        request.setType("Travail");
        request.setDateCreation(LocalDate.of(2023, 1, 1));

        dto = new DemandeAttestationDto();
        dto.setId(1L);
        dto.setMatricule("12345");
        dto.setType("Travail");
        dto.setDateCreation(LocalDate.of(2023, 1, 1));
    }

    @Test
    void shouldFindByIdSuccessfully() {
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        doNothing().when(scopeService).requireOwnershipByMatricule("12345");
        when(mapper.toDto(entity)).thenReturn(dto);

        DemandeAttestationDto result = service.findById(1L);

        assertNotNull(result);
        assertEquals("Travail", result.getType());
        verify(repository, times(1)).findById(1L);
    }

    @Test
    void shouldThrowExceptionWhenFindByIdNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> service.findById(99L)
        );

        assertEquals("DemandeAttestation not found id=99", exception.getMessage());
    }

    @Test
    void shouldCreateSuccessfully() {
        when(mapper.toEntity(request)).thenReturn(entity);
        when(repository.save(any(DemandeAttestationEntity.class))).thenReturn(entity);
        when(mapper.toDto(entity)).thenReturn(dto);

        DemandeAttestationDto result = service.create(request);

        assertNotNull(result);
        assertEquals("Travail", result.getType());
        verify(repository, times(1)).save(any(DemandeAttestationEntity.class));
    }

    @Test
    void shouldUpdateSuccessfully() {
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        doNothing().when(scopeService).requireOwnershipByMatricule("12345");
        doNothing().when(mapper).updateEntityFromRequest(any(DemandeAttestationCreateUpdateRequest.class), any(DemandeAttestationEntity.class));
        when(repository.save(any(DemandeAttestationEntity.class))).thenReturn(entity);
        when(mapper.toDto(entity)).thenReturn(dto);

        DemandeAttestationDto result = service.update(1L, request);

        assertNotNull(result);
        assertEquals("Travail", result.getType());
        verify(repository, times(1)).save(any(DemandeAttestationEntity.class));
    }

    @Test
    void shouldThrowExceptionWhenUpdateNotFound() {
        when(repository.findById(1L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> service.update(1L, request)
        );

        assertEquals("DemandeAttestation not found id=1", exception.getMessage());
    }

    @Test
    void shouldDeleteSuccessfully() {
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        doNothing().when(scopeService).requireOwnershipByMatricule("12345");
        doNothing().when(repository).delete(entity);

        service.delete(1L);

        verify(repository, times(1)).delete(entity);
    }
}
