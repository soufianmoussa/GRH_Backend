package com.example.sirh.service.InitialisationMatricules;

import com.example.sirh.dto.InitialisationMatricules.MatriculeCreateUpdateRequest;
import com.example.sirh.dto.InitialisationMatricules.MatriculeDto;
import com.example.sirh.entity.InitialisationMatricules.MatriculeEntity;
import com.example.sirh.exception.ResourceNotFoundException;
import com.example.sirh.mapper.InitialisationMatricules.MatriculeMapper;
import com.example.sirh.repository.InitialisationMatricules.MatriculeRepository;
import com.example.sirh.service.InitialisationMatricules.impl.MatriculeServiceImpl;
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
public class MatriculeServiceTest {

    @Mock
    private MatriculeRepository repository;

    @Mock
    private MatriculeMapper mapper;

    @InjectMocks
    private MatriculeServiceImpl service;

    private MatriculeEntity entity;
    private MatriculeCreateUpdateRequest request;
    private MatriculeDto dto;

    @BeforeEach
    void setUp() {
        entity = new MatriculeEntity();
        entity.setId(1L);
        entity.setMatricule("MAT123");
        entity.setDomaine("IT");

        request = new MatriculeCreateUpdateRequest();
        request.setMatricule("MAT123");
        request.setDomaine("IT");

        dto = new MatriculeDto();
        dto.setId(1L);
        dto.setMatricule("MAT123");
        dto.setDomaine("IT");
    }

    @Test
    void shouldFindByIdSuccessfully() {
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(mapper.toDto(entity)).thenReturn(dto);

        MatriculeDto result = service.findById(1L);

        assertNotNull(result);
        assertEquals("MAT123", result.getMatricule());
        verify(repository, times(1)).findById(1L);
    }

    @Test
    void shouldThrowExceptionWhenFindByIdNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> service.findById(99L)
        );

        assertEquals("Matricule not found with id=99", exception.getMessage());
    }

    @Test
    void shouldCreateSuccessfully() {
        when(repository.existsByMatricule("MAT123")).thenReturn(false);
        when(mapper.toEntity(request)).thenReturn(entity);
        when(repository.save(any(MatriculeEntity.class))).thenReturn(entity);
        when(mapper.toDto(entity)).thenReturn(dto);

        MatriculeDto result = service.create(request);

        assertNotNull(result);
        assertEquals("MAT123", result.getMatricule());
        verify(repository, times(1)).save(any(MatriculeEntity.class));
    }

    @Test
    void shouldUpdateSuccessfully() {
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        doNothing().when(mapper).updateEntityFromRequest(any(MatriculeCreateUpdateRequest.class), any(MatriculeEntity.class));
        when(repository.save(any(MatriculeEntity.class))).thenReturn(entity);
        when(mapper.toDto(entity)).thenReturn(dto);

        MatriculeDto result = service.update(1L, request);

        assertNotNull(result);
        assertEquals("MAT123", result.getMatricule());
        verify(repository, times(1)).save(any(MatriculeEntity.class));
    }

    @Test
    void shouldThrowExceptionWhenUpdateNotFound() {
        when(repository.findById(1L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> service.update(1L, request)
        );

        assertEquals("Matricule not found with id=1", exception.getMessage());
    }

    @Test
    void shouldDeleteSuccessfully() {
        when(repository.existsById(1L)).thenReturn(true);
        doNothing().when(repository).deleteById(1L);

        service.delete(1L);

        verify(repository, times(1)).deleteById(1L);
    }
}
