package com.example.sirh.controller.famille_professionnelle;

import com.example.sirh.dto.famille_professionnelle.FamilleProfessionnelleCreateUpdateRequest;
import com.example.sirh.dto.famille_professionnelle.FamilleProfessionnelleDto;
import com.example.sirh.service.famille_professionnelle.FamilleProfessionnelleService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class FamilleProfessionnelleControllerTest {

    @Mock
    private FamilleProfessionnelleService service;

    @InjectMocks
    private FamilleProfessionnelleController controller;

    private FamilleProfessionnelleDto dto;
    private FamilleProfessionnelleCreateUpdateRequest request;

    @BeforeEach
    void setUp() {
        dto = new FamilleProfessionnelleDto();
        dto.setId(1L);

        request = new FamilleProfessionnelleCreateUpdateRequest();
        request.setFamille("Famille 1");
    }

    @Test
    void shouldFindById() {
        when(service.findById(1L)).thenReturn(dto);

        FamilleProfessionnelleDto response = controller.getById(1L);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        verify(service, times(1)).findById(1L);
    }

    @Test
    void shouldCreate() {
        when(service.create(any(FamilleProfessionnelleCreateUpdateRequest.class))).thenReturn(dto);

        FamilleProfessionnelleDto response = controller.create(request);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        verify(service, times(1)).create(request);
    }

    @Test
    void shouldUpdate() {
        Long id = 1L;
        when(service.update(eq(id), any(FamilleProfessionnelleCreateUpdateRequest.class))).thenReturn(dto);

        FamilleProfessionnelleDto response = controller.update(id, request);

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
