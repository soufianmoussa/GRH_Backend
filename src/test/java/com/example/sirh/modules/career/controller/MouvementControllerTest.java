package com.example.sirh.modules.career.controller;

import com.example.sirh.modules.career.dto.MouvementDto;
import com.example.sirh.modules.career.enums.TypeActe;
import com.example.sirh.modules.career.service.MouvementService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class MouvementControllerTest {

    @Mock
    private MouvementService mouvementService;

    @InjectMocks
    private MouvementController mouvementController;

    private MouvementDto mouvementDto;

    @BeforeEach
    void setUp() {
        mouvementDto = new MouvementDto();
        mouvementDto.setId(1L);
        mouvementDto.setAgentId(10L);
        mouvementDto.setMatricule("12345678");
        mouvementDto.setDateEffet(LocalDate.of(2023, 10, 1));
        mouvementDto.setDateFinPrevisionnelle(LocalDate.of(2023, 10, 15));
        mouvementDto.setActe("Avertissement");
        mouvementDto.setTypeActe(TypeActe.SA);
    }

    @Test
    void shouldGetMouvementById() {
        // Arrange
        when(mouvementService.getById(1L)).thenReturn(mouvementDto);

        // Act
        MouvementDto result = mouvementController.getById(1L);

        // Assert
        assertNotNull(result);
        assertEquals("12345678", result.getMatricule());
        assertEquals(10L, result.getAgentId());
        verify(mouvementService, times(1)).getById(1L);
    }

    @Test
    void shouldCreateMouvement() {
        // Arrange
        when(mouvementService.save(any(MouvementDto.class))).thenReturn(mouvementDto);

        // Act
        MouvementDto result = mouvementController.create(mouvementDto);

        // Assert
        assertNotNull(result);
        assertEquals("12345678", result.getMatricule());
        assertEquals(10L, result.getAgentId());
        verify(mouvementService, times(1)).save(mouvementDto);
    }

    @Test
    void shouldUpdateMouvement() {
        // Arrange
        Long id = 1L;
        when(mouvementService.update(any(Long.class), any(MouvementDto.class))).thenReturn(mouvementDto);

        // Act
        MouvementDto result = mouvementController.update(id, mouvementDto);

        // Assert
        assertNotNull(result);
        assertEquals("12345678", result.getMatricule());
        assertEquals(10L, result.getAgentId());
        verify(mouvementService, times(1)).update(id, mouvementDto);
    }

    @Test
    void shouldDeleteMouvement() {
        // Arrange
        long id = 1L;
        doNothing().when(mouvementService).delete(id);

        // Act
        mouvementController.delete(id);

        // Assert
        verify(mouvementService, times(1)).delete(id);
    }
}
