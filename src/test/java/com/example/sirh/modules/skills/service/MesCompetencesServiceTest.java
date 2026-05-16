package com.example.sirh.modules.skills.service;

import com.example.sirh.modules.auth.service.ISecurityScopeService;
import com.example.sirh.modules.skills.dto.MesCompetencesCreateUpdateRequest;
import com.example.sirh.modules.skills.dto.MesCompetencesDto;
import com.example.sirh.modules.skills.entity.MesCompetencesEntity;
import com.example.sirh.shared.exception.ResourceNotFoundException;
import com.example.sirh.modules.skills.mapper.MesCompetencesMapper;
import com.example.sirh.modules.skills.repository.MesCompetencesRepository;
import com.example.sirh.modules.skills.service.impl.MesCompetencesServiceImpl;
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
public class MesCompetencesServiceTest {

    @Mock
    private MesCompetencesRepository repository;

    @Mock
    private MesCompetencesMapper mapper;

    @Mock
    private ISecurityScopeService scopeService;

    @InjectMocks
    private MesCompetencesServiceImpl service;

    private MesCompetencesEntity entity;
    private MesCompetencesDto dto;
    private MesCompetencesCreateUpdateRequest request;

    @BeforeEach
    void setUp() {
        entity = new MesCompetencesEntity();
        entity.setId(1L);
        entity.setMatricule("12345");

        dto = new MesCompetencesDto();
        dto.setId(1L);
        dto.setMatricule("12345");

        request = new MesCompetencesCreateUpdateRequest();
    }

    @Test
    void shouldFindByIdSuccessfully() {
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        doNothing().when(scopeService).requireOwnershipByMatricule("12345");
        when(mapper.toDto(entity)).thenReturn(dto);

        MesCompetencesDto result = service.findById(1L);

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

        assertEquals("MesCompetences not found with id=99", exception.getMessage());
    }

    @Test
    void shouldCreateSuccessfully() {
        when(mapper.toEntity(request)).thenReturn(entity);
        when(scopeService.currentMatricule()).thenReturn("12345");
        when(repository.save(any(MesCompetencesEntity.class))).thenReturn(entity);
        when(mapper.toDto(entity)).thenReturn(dto);

        MesCompetencesDto result = service.create(request);

        assertNotNull(result);
        assertEquals("12345", result.getMatricule());
        verify(repository, times(1)).save(any(MesCompetencesEntity.class));
    }

    @Test
    void shouldUpdateSuccessfully() {
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        doNothing().when(scopeService).requireOwnershipByMatricule("12345");
        doNothing().when(mapper).updateEntityFromRequest(request, entity);
        when(repository.save(any(MesCompetencesEntity.class))).thenReturn(entity);
        when(mapper.toDto(entity)).thenReturn(dto);

        MesCompetencesDto result = service.update(1L, request);

        assertNotNull(result);
        assertEquals("12345", result.getMatricule());
        verify(repository, times(1)).save(any(MesCompetencesEntity.class));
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
