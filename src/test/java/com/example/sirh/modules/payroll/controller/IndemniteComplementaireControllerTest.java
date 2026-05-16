package com.example.sirh.modules.payroll.controller;

import com.example.sirh.modules.payroll.dto.IndemniteComplementaireDto;
import com.example.sirh.modules.payroll.service.IndemniteComplementaireService;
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
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class IndemniteComplementaireControllerTest {

    @Mock
    private IndemniteComplementaireService service;

    @InjectMocks
    private IndemniteComplementaireController controller;

    private IndemniteComplementaireDto dto;

    @BeforeEach
    void setUp() {
        dto = new IndemniteComplementaireDto(
                1L, 1L, "MAT123", "Nom", "Prenom", "Rubrique", 100.0, 1.0, "Mois", LocalDate.now()
        );
    }

    @Test
    void shouldGetById() {
        when(service.getById(1L)).thenReturn(dto);

        IndemniteComplementaireDto result = controller.getById(1L);

        assertNotNull(result);
        assertEquals("Rubrique", result.rubrique());
        verify(service, times(1)).getById(1L);
    }

    @Test
    void shouldCreate() {
        when(service.create(any(IndemniteComplementaireDto.class))).thenReturn(dto);

        IndemniteComplementaireDto result = controller.create(dto);

        assertNotNull(result);
        assertEquals("Rubrique", result.rubrique());
        verify(service, times(1)).create(dto);
    }

    @Test
    void shouldUpdate() {
        Long id = 1L;
        when(service.update(eq(id), any(IndemniteComplementaireDto.class))).thenReturn(dto);

        IndemniteComplementaireDto result = controller.update(id, dto);

        assertNotNull(result);
        assertEquals("Rubrique", result.rubrique());
        verify(service, times(1)).update(id, dto);
    }

    @Test
    void shouldDelete() {
        long id = 1L;
        doNothing().when(service).delete(id);

        controller.delete(id);

        verify(service, times(1)).delete(id);
    }
}
