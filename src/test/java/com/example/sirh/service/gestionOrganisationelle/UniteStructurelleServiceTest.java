package com.example.sirh.service.gestionOrganisationelle;

import com.example.sirh.dto.gestionOrganisationelle.UniteStructurelleCreateUpdateRequest;
import com.example.sirh.dto.gestionOrganisationelle.UniteStructurelleDto;
import com.example.sirh.entity.gestionOrganisationelle.UniteStructurelleEntity;
import com.example.sirh.enums.TypeUniteStructurelle;
import com.example.sirh.exception.BadRequestException;
import com.example.sirh.exception.ResourceNotFoundException;
import com.example.sirh.mapper.gestionOrganisationelle.UniteStructurelleMapper;
import com.example.sirh.repository.gestionOrganisationelle.UniteStructurelleRepository;
import com.example.sirh.service.gestionOrganisationelle.impl.UniteStructurelleServiceImpl;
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
public class UniteStructurelleServiceTest {

    @Mock
    private UniteStructurelleRepository repository;

    @Mock
    private UniteStructurelleMapper mapper;

    @InjectMocks
    private UniteStructurelleServiceImpl service;

    private UniteStructurelleDto dto;
    private UniteStructurelleCreateUpdateRequest createUpdateRequest;
    private UniteStructurelleEntity entity;

    @BeforeEach
    void setUp() {
        dto = new UniteStructurelleDto();
        dto.setId(1L);
        dto.setCode("DIR-01");
        dto.setAbreviation("DIR");
        dto.setLibelle("Direction Générale");
        dto.setType(TypeUniteStructurelle.DIRECTION);
        dto.setParentId(null);

        createUpdateRequest = new UniteStructurelleCreateUpdateRequest();
        createUpdateRequest.setCode("DIR-01");
        createUpdateRequest.setAbreviation("DIR");
        createUpdateRequest.setLibelle("Direction Générale");
        createUpdateRequest.setType(TypeUniteStructurelle.DIRECTION);
        createUpdateRequest.setParentId(null);

        entity = new UniteStructurelleEntity();
        entity.setId(1L);
        entity.setCode("DIR-01");
        entity.setAbreviation("DIR");
        entity.setLibelle("Direction Générale");
        entity.setType(TypeUniteStructurelle.DIRECTION);
        entity.setParent(null);
    }

    @Test
    void shouldCreateSuccessfully() {
        // Arrange
        when(repository.existsByCode(anyString())).thenReturn(false);
        when(mapper.toEntity(any(UniteStructurelleCreateUpdateRequest.class))).thenReturn(entity);
        when(repository.save(any(UniteStructurelleEntity.class))).thenReturn(entity);
        when(mapper.toDto(any(UniteStructurelleEntity.class))).thenReturn(dto);

        // Act
        UniteStructurelleDto result = service.create(createUpdateRequest);

        // Assert
        assertNotNull(result);
        assertEquals(TypeUniteStructurelle.DIRECTION, result.getType());
        assertEquals("Direction Générale", result.getLibelle());

        verify(repository, times(1)).existsByCode(createUpdateRequest.getCode());
        verify(repository, times(1)).save(any(UniteStructurelleEntity.class));
        verify(mapper, times(1)).toEntity(createUpdateRequest);
        verify(mapper, times(1)).toDto(entity);
    }

    @Test
    void shouldFindByIdSuccessfully() {
        // Arrange
        Long id = 1L;
        when(repository.findById(id)).thenReturn(Optional.of(entity));
        when(mapper.toDto(entity)).thenReturn(dto);

        // Act
        UniteStructurelleDto retrieved = service.findById(id);

        // Assert
        assertNotNull(retrieved);
        assertEquals(id, retrieved.getId());
        assertEquals("DIR-01", retrieved.getCode());
        assertEquals(TypeUniteStructurelle.DIRECTION, retrieved.getType());

        verify(repository, times(1)).findById(id);
    }

    @Test
    void shouldThrowExceptionWhenNotFoundById() {
        // Arrange
        long invalidId = 99L;
        when(repository.findById(invalidId)).thenReturn(Optional.empty());

        // Act & Assert
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> service.findById(invalidId)
        );

        assertEquals("Unité Structurelle introuvable avec l'id=" + invalidId, exception.getMessage());
        verify(repository, times(1)).findById(invalidId);
    }

    @Test
    void shouldThrowExceptionWhenDeletingNonExistent() {
        // Arrange
        long invalidId = 88L;
        when(repository.existsById(invalidId)).thenReturn(false);

        // Act & Assert
        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> service.delete(invalidId)
        );

        assertEquals("Unité Structurelle introuvable avec l'id=" + invalidId, exception.getMessage());
        
        verify(repository, times(1)).existsById(invalidId);
        verify(repository, never()).deleteById(anyLong());
    }

    @Test
    void shouldThrowExceptionWhenCodeAlreadyExistsOnCreate() {
        // Arrange
        when(repository.existsByCode(createUpdateRequest.getCode())).thenReturn(true);

        // Act & Assert
        BadRequestException exception = assertThrows(
                BadRequestException.class,
                () -> service.create(createUpdateRequest)
        );

        assertEquals("Ce code existe déjà", exception.getMessage());
        verify(repository, never()).save(any(UniteStructurelleEntity.class));
    }
}
