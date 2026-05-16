package com.example.sirh.modules.organization.controller;

import com.example.sirh.modules.organization.criteria.UniteStructurelleCriteria;
import com.example.sirh.modules.organization.dto.UniteStructurelleCreateUpdateRequest;
import com.example.sirh.modules.organization.dto.UniteStructurelleDto;
import com.example.sirh.modules.organization.enums.TypeUniteStructurelle;
import com.example.sirh.modules.organization.service.UniteStructurelleService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class UniteStructurelleControllerTest {

    @Mock
    private UniteStructurelleService uniteStructurelleService;

    @InjectMocks
    private UniteStructurelleController uniteStructurelleController;

    private UniteStructurelleDto uniteStructurelleDto;
    private UniteStructurelleCreateUpdateRequest createUpdateRequest;

    @BeforeEach
    void setUp() {
        uniteStructurelleDto = new UniteStructurelleDto();
        uniteStructurelleDto.setId(1L);
        uniteStructurelleDto.setCode("D-01");
        uniteStructurelleDto.setAbreviation("DIR");
        uniteStructurelleDto.setLibelle("Direction Générale");
        uniteStructurelleDto.setType(TypeUniteStructurelle.DIRECTION);
        uniteStructurelleDto.setParentId(null);

        createUpdateRequest = new UniteStructurelleCreateUpdateRequest();
        createUpdateRequest.setCode("D-01");
        createUpdateRequest.setAbreviation("DIR");
        createUpdateRequest.setLibelle("Direction Générale");
        createUpdateRequest.setType(TypeUniteStructurelle.DIRECTION);
        createUpdateRequest.setParentId(null);
    }

    @Test
    void shouldGetAllUniteStructurelles() {
        // Arrange
        Page<UniteStructurelleDto> page = new PageImpl<>(List.of(uniteStructurelleDto));
        when(uniteStructurelleService.findAll(any(UniteStructurelleCriteria.class), any(Pageable.class))).thenReturn(page);

        // Act
        Page<UniteStructurelleDto> result = uniteStructurelleController.getAll(new UniteStructurelleCriteria(), Pageable.unpaged());

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals("D-01", result.getContent().get(0).getCode());
        verify(uniteStructurelleService, times(1)).findAll(any(UniteStructurelleCriteria.class), any(Pageable.class));
    }

    @Test
    void shouldGetUniteStructurelleById() {
        // Arrange
        when(uniteStructurelleService.findById(1L)).thenReturn(uniteStructurelleDto);

        // Act
        UniteStructurelleDto result = uniteStructurelleController.getById(1L);

        // Assert
        assertNotNull(result);
        assertEquals("D-01", result.getCode());
        assertEquals("Direction Générale", result.getLibelle());
        verify(uniteStructurelleService, times(1)).findById(1L);
    }

    @Test
    void shouldCreateUniteStructurelle() {
        // Arrange
        when(uniteStructurelleService.create(any(UniteStructurelleCreateUpdateRequest.class))).thenReturn(uniteStructurelleDto);

        // Act
        UniteStructurelleDto result = uniteStructurelleController.create(createUpdateRequest);

        // Assert
        assertNotNull(result);
        assertEquals("D-01", result.getCode());
        assertEquals(TypeUniteStructurelle.DIRECTION, result.getType());
        verify(uniteStructurelleService, times(1)).create(createUpdateRequest);
    }

    @Test
    void shouldUpdateUniteStructurelle() {
        // Arrange
        Long id = 1L;
        when(uniteStructurelleService.update(any(Long.class), any(UniteStructurelleCreateUpdateRequest.class))).thenReturn(uniteStructurelleDto);

        // Act
        UniteStructurelleDto result = uniteStructurelleController.update(id, createUpdateRequest);

        // Assert
        assertNotNull(result);
        assertEquals("D-01", result.getCode());
        assertEquals(TypeUniteStructurelle.DIRECTION, result.getType());
        verify(uniteStructurelleService, times(1)).update(id, createUpdateRequest);
    }

    @Test
    void shouldDeleteUniteStructurelle() {
        // Arrange
        long id = 1L;
        doNothing().when(uniteStructurelleService).delete(id);

        // Act
        uniteStructurelleController.delete(id);

        // Assert
        verify(uniteStructurelleService, times(1)).delete(id);
    }
}
