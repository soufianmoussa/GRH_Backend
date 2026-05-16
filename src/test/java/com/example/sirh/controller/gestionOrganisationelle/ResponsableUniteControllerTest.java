package com.example.sirh.controller.gestionOrganisationelle;

import com.example.sirh.criteria.gestionOrganisationelle.ResponsableUniteCriteria;
import com.example.sirh.dto.gestionOrganisationelle.ResponsableUniteCreateUpdateRequest;
import com.example.sirh.dto.gestionOrganisationelle.ResponsableUniteDto;
import com.example.sirh.service.gestionOrganisationelle.ResponsableUniteService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ResponsableUniteControllerTest {

    @Mock
    private ResponsableUniteService responsableUniteService;

    @InjectMocks
    private ResponsableUniteController responsableUniteController;

    private ResponsableUniteDto responsableUniteDto;
    private ResponsableUniteCreateUpdateRequest createUpdateRequest;

    @BeforeEach
    void setUp() {
        responsableUniteDto = new ResponsableUniteDto();
        responsableUniteDto.setId(1L);
        responsableUniteDto.setUniteId(10L);
        responsableUniteDto.setAgentId(100L);
        responsableUniteDto.setDateDebut(LocalDate.of(2023, 1, 1));
        responsableUniteDto.setDateFin(LocalDate.of(2024, 1, 1));

        createUpdateRequest = new ResponsableUniteCreateUpdateRequest();
        createUpdateRequest.setUniteId(10L);
        createUpdateRequest.setAgentId(100L);
        createUpdateRequest.setDateDebut(LocalDate.of(2023, 1, 1));
        createUpdateRequest.setDateFin(LocalDate.of(2024, 1, 1));
    }

    @Test
    void shouldGetAllResponsablesUnite() {
        // Arrange
        Page<ResponsableUniteDto> page = new PageImpl<>(List.of(responsableUniteDto));
        when(responsableUniteService.findAll(any(ResponsableUniteCriteria.class), any(Pageable.class))).thenReturn(page);

        // Act
        Page<ResponsableUniteDto> result = responsableUniteController.getAll(new ResponsableUniteCriteria(), Pageable.unpaged());

        // Assert
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals(10L, result.getContent().get(0).getUniteId());
        verify(responsableUniteService, times(1)).findAll(any(ResponsableUniteCriteria.class), any(Pageable.class));
    }

    @Test
    void shouldGetResponsableUniteById() {
        // Arrange
        when(responsableUniteService.findById(1L)).thenReturn(responsableUniteDto);

        // Act
        ResponsableUniteDto result = responsableUniteController.getById(1L);

        // Assert
        assertNotNull(result);
        assertEquals(10L, result.getUniteId());
        assertEquals(100L, result.getAgentId());
        verify(responsableUniteService, times(1)).findById(1L);
    }

    @Test
    void shouldCreateResponsableUnite() {
        // Arrange
        when(responsableUniteService.create(any(ResponsableUniteCreateUpdateRequest.class))).thenReturn(responsableUniteDto);

        // Act
        ResponsableUniteDto result = responsableUniteController.create(createUpdateRequest);

        // Assert
        assertNotNull(result);
        assertEquals(10L, result.getUniteId());
        assertEquals(100L, result.getAgentId());
        verify(responsableUniteService, times(1)).create(createUpdateRequest);
    }

    @Test
    void shouldUpdateResponsableUnite() {
        // Arrange
        Long id = 1L;
        when(responsableUniteService.update(any(Long.class), any(ResponsableUniteCreateUpdateRequest.class))).thenReturn(responsableUniteDto);

        // Act
        ResponsableUniteDto result = responsableUniteController.update(id, createUpdateRequest);

        // Assert
        assertNotNull(result);
        assertEquals(10L, result.getUniteId());
        assertEquals(100L, result.getAgentId());
        verify(responsableUniteService, times(1)).update(id, createUpdateRequest);
    }

    @Test
    void shouldDeleteResponsableUnite() {
        // Arrange
        long id = 1L;
        doNothing().when(responsableUniteService).delete(id);

        // Act
        responsableUniteController.delete(id);

        // Assert
        verify(responsableUniteService, times(1)).delete(id);
    }
}
