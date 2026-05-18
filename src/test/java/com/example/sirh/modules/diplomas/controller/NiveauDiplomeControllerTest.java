package com.example.sirh.modules.diplomas.controller;

import com.example.sirh.modules.diplomas.dto.NiveauDiplomeCreateUpdateRequest;
import com.example.sirh.modules.diplomas.dto.NiveauDiplomeDto;
import com.example.sirh.modules.diplomas.service.NiveauDiplomeService;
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
public class NiveauDiplomeControllerTest {

    @Mock
    private NiveauDiplomeService service;

    @InjectMocks
    private NiveauDiplomeController controller;

    private NiveauDiplomeDto dto;
    private NiveauDiplomeCreateUpdateRequest request;

    @BeforeEach
    void setUp() {
        dto = new NiveauDiplomeDto();
        dto.setId(1L);
        dto.setLibelle("TestNiveau");

        request = new NiveauDiplomeCreateUpdateRequest();
        request.setLibelle("TestNiveau");
    }

    @Test
    void shouldGetById() {
        when(service.findById(1L)).thenReturn(dto);

        NiveauDiplomeDto result = controller.getById(1L);

        assertNotNull(result);
        assertEquals("TestNiveau", result.getLibelle());
        verify(service, times(1)).findById(1L);
    }

    @Test
    void shouldCreate() {
        when(service.create(any(NiveauDiplomeCreateUpdateRequest.class))).thenReturn(dto);

        NiveauDiplomeDto result = controller.create(request);

        assertNotNull(result);
        assertEquals("TestNiveau", result.getLibelle());
        verify(service, times(1)).create(request);
    }

    @Test
    void shouldUpdate() {
        Long id = 1L;
        when(service.update(eq(id), any(NiveauDiplomeCreateUpdateRequest.class))).thenReturn(dto);

        NiveauDiplomeDto result = controller.update(id, request);

        assertNotNull(result);
        assertEquals("TestNiveau", result.getLibelle());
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
