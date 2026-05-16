package com.example.sirh.modules.career.service;

import com.example.sirh.modules.career.dto.EchelonCreateUpdateRequest;
import com.example.sirh.modules.career.dto.EchelonDto;
import com.example.sirh.modules.career.entity.EchelonEntity;
import com.example.sirh.shared.exception.ResourceNotFoundException;
import com.example.sirh.modules.career.mapper.EchelonMapper;
import com.example.sirh.modules.career.repository.EchelonRepository;
import com.example.sirh.modules.career.service.impl.EchelonServiceImpl;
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
public class EchelonServiceTest {

    @Mock
    private EchelonRepository repository;

    @Mock
    private EchelonMapper mapper;

    @InjectMocks
    private EchelonServiceImpl service;

    private EchelonEntity entity;
    private EchelonCreateUpdateRequest request;
    private EchelonDto dto;

    @BeforeEach
    void setUp() {
        entity = new EchelonEntity();
        entity.setId(1L);
        entity.setEchelon("TestEchelon");

        request = new EchelonCreateUpdateRequest();
        request.setEchelon("TestEchelon");

        dto = new EchelonDto();
        dto.setId(1L);
        dto.setEchelon("TestEchelon");
    }

    @Test
    void shouldFindByIdSuccessfully() {
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(mapper.toDto(entity)).thenReturn(dto);

        EchelonDto result = service.findById(1L);

        assertNotNull(result);
        assertEquals("TestEchelon", result.getEchelon());
        verify(repository, times(1)).findById(1L);
    }

    @Test
    void shouldThrowExceptionWhenFindByIdNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> service.findById(99L)
        );

        assertEquals("Echelon not found with id=99", exception.getMessage());
    }

    @Test
    void shouldCreateSuccessfully() {
        when(mapper.toEntity(request)).thenReturn(entity);
        when(repository.save(any(EchelonEntity.class))).thenReturn(entity);
        when(mapper.toDto(entity)).thenReturn(dto);

        EchelonDto result = service.create(request);

        assertNotNull(result);
        assertEquals("TestEchelon", result.getEchelon());
        verify(repository, times(1)).save(any(EchelonEntity.class));
    }

    @Test
    void shouldUpdateSuccessfully() {
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        doNothing().when(mapper).updateEntityFromRequest(any(EchelonCreateUpdateRequest.class), any(EchelonEntity.class));
        when(repository.save(any(EchelonEntity.class))).thenReturn(entity);
        when(mapper.toDto(entity)).thenReturn(dto);

        EchelonDto result = service.update(1L, request);

        assertNotNull(result);
        assertEquals("TestEchelon", result.getEchelon());
        verify(repository, times(1)).save(any(EchelonEntity.class));
    }

    @Test
    void shouldDeleteSuccessfully() {
        when(repository.existsById(1L)).thenReturn(true);
        doNothing().when(repository).deleteById(1L);

        service.delete(1L);

        verify(repository, times(1)).deleteById(1L);
    }
}
