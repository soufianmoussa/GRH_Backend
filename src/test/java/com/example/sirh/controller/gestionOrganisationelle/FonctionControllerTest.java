package com.example.sirh.controller.gestionOrganisationelle;

import com.example.sirh.dto.gestionOrganisationelle.FonctionCreateUpdateRequest;
import com.example.sirh.dto.gestionOrganisationelle.FonctionDto;
import com.example.sirh.service.gestionOrganisationelle.FonctionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class FonctionControllerTest {

    @Mock
    private FonctionService service;

    @InjectMocks
    private FonctionController controller;

    private FonctionDto dto;
    private FonctionCreateUpdateRequest request;

    @BeforeEach
    void setUp() {
        dto = new FonctionDto();
        dto.setId(1L);
        dto.setCode("F01");
        dto.setLibelle("Fonction Test");

        request = new FonctionCreateUpdateRequest();
        request.setCode("F01");
        request.setLibelle("Fonction Test");
    }

    @Test
    void shouldGetById() {
        when(service.findById(1L)).thenReturn(dto);

        FonctionDto result = controller.getById(1L);

        assertNotNull(result);
        assertEquals("F01", result.getCode());
        assertEquals("Fonction Test", result.getLibelle());
        verify(service, times(1)).findById(1L);
    }

    @Test
    void shouldCreate() {
        when(service.create(any(FonctionCreateUpdateRequest.class))).thenReturn(dto);

        FonctionDto result = controller.create(request);

        assertNotNull(result);
        assertEquals("F01", result.getCode());
        verify(service, times(1)).create(request);
    }

    @Test
    void shouldUpdate() {
        Long id = 1L;
        when(service.update(eq(id), any(FonctionCreateUpdateRequest.class))).thenReturn(dto);

        FonctionDto result = controller.update(id, request);

        assertNotNull(result);
        assertEquals("F01", result.getCode());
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
