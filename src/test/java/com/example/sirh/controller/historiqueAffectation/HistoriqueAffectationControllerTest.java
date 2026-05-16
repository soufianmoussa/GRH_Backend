package com.example.sirh.controller.historiqueAffectation;

import com.example.sirh.dto.historiqueAffectation.HistoriqueAffectationCreateUpdateRequest;
import com.example.sirh.dto.historiqueAffectation.HistoriqueAffectationDto;
import com.example.sirh.service.historiqueAffectation.HistoriqueAffectationService;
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
public class HistoriqueAffectationControllerTest {

    @Mock
    private HistoriqueAffectationService service;

    @InjectMocks
    private HistoriqueAffectationController controller;

    private HistoriqueAffectationDto dto;
    private HistoriqueAffectationCreateUpdateRequest request;

    @BeforeEach
    void setUp() {
        dto = new HistoriqueAffectationDto();
        dto.setId(1L);

        request = new HistoriqueAffectationCreateUpdateRequest();
        request.setMatricule("12345");
        request.setDateEffet(LocalDate.now());
    }

    @Test
    void shouldFindById() {
        when(service.findById(1L)).thenReturn(dto);

        HistoriqueAffectationDto response = controller.findById(1L);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        verify(service, times(1)).findById(1L);
    }

    @Test
    void shouldCreate() {
        when(service.create(any(HistoriqueAffectationCreateUpdateRequest.class))).thenReturn(dto);

        HistoriqueAffectationDto response = controller.create(request);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        verify(service, times(1)).create(request);
    }

    @Test
    void shouldUpdate() {
        Long id = 1L;
        when(service.update(eq(id), any(HistoriqueAffectationCreateUpdateRequest.class))).thenReturn(dto);

        HistoriqueAffectationDto response = controller.update(id, request);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        verify(service, times(1)).update(id, request);
    }

    @Test
    void shouldDelete() {
        long id = 1L;
        doNothing().when(service).delete(id);

        controller.delete(id);

        verify(service, times(1)).delete(id);
    }
}
