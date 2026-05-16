package com.example.sirh.modules.career.service;

import com.example.sirh.modules.career.dto.EchelleCreateUpdateRequest;
import com.example.sirh.modules.career.dto.EchelleDto;
import com.example.sirh.modules.career.entity.EchelleEntity;
import com.example.sirh.shared.exception.ResourceNotFoundException;
import com.example.sirh.modules.career.mapper.EchelleMapper;
import com.example.sirh.modules.career.repository.EchelleRepository;
import com.example.sirh.modules.career.service.impl.EchelleServiceImpl;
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
public class EchelleServiceTest {

    @Mock
    private EchelleRepository repository;

    @Mock
    private EchelleMapper mapper;

    @InjectMocks
    private EchelleServiceImpl service;

    private EchelleEntity entity;
    private EchelleCreateUpdateRequest request;
    private EchelleDto dto;

    @BeforeEach
    void setUp() {
        entity = new EchelleEntity();
        entity.setId(1L);
        entity.setEchelle("TestEchelle");

        request = new EchelleCreateUpdateRequest();
        request.setEchelle("TestEchelle");

        dto = new EchelleDto();
        dto.setId(1L);
        dto.setEchelle("TestEchelle");
    }

    @Test
    void shouldFindByIdSuccessfully() {
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(mapper.toDto(entity)).thenReturn(dto);

        EchelleDto result = service.findById(1L);

        assertNotNull(result);
        assertEquals("TestEchelle", result.getEchelle());
        verify(repository, times(1)).findById(1L);
    }

    @Test
    void shouldThrowExceptionWhenFindByIdNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> service.findById(99L)
        );

        assertEquals("Echelle not found with id=99", exception.getMessage());
    }

    @Test
    void shouldCreateSuccessfully() {
        when(mapper.toEntity(request)).thenReturn(entity);
        when(repository.save(any(EchelleEntity.class))).thenReturn(entity);
        when(mapper.toDto(entity)).thenReturn(dto);

        EchelleDto result = service.create(request);

        assertNotNull(result);
        assertEquals("TestEchelle", result.getEchelle());
        verify(repository, times(1)).save(any(EchelleEntity.class));
    }

    @Test
    void shouldUpdateSuccessfully() {
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        doNothing().when(mapper).updateEntityFromRequest(any(EchelleCreateUpdateRequest.class), any(EchelleEntity.class));
        when(repository.save(any(EchelleEntity.class))).thenReturn(entity);
        when(mapper.toDto(entity)).thenReturn(dto);

        EchelleDto result = service.update(1L, request);

        assertNotNull(result);
        assertEquals("TestEchelle", result.getEchelle());
        verify(repository, times(1)).save(any(EchelleEntity.class));
    }

    @Test
    void shouldDeleteSuccessfully() {
        when(repository.existsById(1L)).thenReturn(true);
        doNothing().when(repository).deleteById(1L);

        service.delete(1L);

        verify(repository, times(1)).deleteById(1L);
    }
}
