package com.example.sirh.modules.diplomas.service;


import com.example.sirh.modules.diplomas.service.impl.FormationInitialeServiceImpl;
import com.example.sirh.modules.diplomas.dto.FormationInitialeCreateUpdateRequest;
import com.example.sirh.modules.diplomas.dto.FormationInitialeDto;
import com.example.sirh.modules.diplomas.entity.FormationInitialeEntity;
import com.example.sirh.shared.exception.ResourceNotFoundException;
import com.example.sirh.modules.diplomas.mapper.FormationInitialeMapper;
import com.example.sirh.modules.diplomas.repository.FormationInitialeRepository;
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
public class FormationInitialeServiceTest {

    @Mock
    private FormationInitialeRepository repository;

    @Mock
    private FormationInitialeMapper mapper;

    @InjectMocks
    private FormationInitialeServiceImpl service;

    private FormationInitialeEntity entity;
    private FormationInitialeCreateUpdateRequest request;
    private FormationInitialeDto dto;

    @BeforeEach
    void setUp() {
        entity = new FormationInitialeEntity();
        entity.setId(1L);
        entity.setLibelle("TestFormation");

        request = new FormationInitialeCreateUpdateRequest();
        request.setLibelle("TestFormation");

        dto = new FormationInitialeDto();
        dto.setId(1L);
        dto.setLibelle("TestFormation");
    }

    @Test
    void shouldFindByIdSuccessfully() {
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(mapper.toDto(entity)).thenReturn(dto);

        FormationInitialeDto result = service.findById(1L);

        assertNotNull(result);
        assertEquals("TestFormation", result.getLibelle());
        verify(repository, times(1)).findById(1L);
    }

    @Test
    void shouldThrowExceptionWhenFindByIdNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> service.findById(99L)
        );

        assertEquals("FormationInitiale not found id=99", exception.getMessage());
    }

    @Test
    void shouldCreateSuccessfully() {
        when(mapper.toEntity(request)).thenReturn(entity);
        when(repository.save(any(FormationInitialeEntity.class))).thenReturn(entity);
        when(mapper.toDto(entity)).thenReturn(dto);

        FormationInitialeDto result = service.create(request);

        assertNotNull(result);
        assertEquals("TestFormation", result.getLibelle());
        verify(repository, times(1)).save(any(FormationInitialeEntity.class));
    }

    @Test
    void shouldDeleteSuccessfully() {
        when(repository.existsById(1L)).thenReturn(true);
        doNothing().when(repository).deleteById(1L);

        service.delete(1L);

        verify(repository, times(1)).deleteById(1L);
    }
}

