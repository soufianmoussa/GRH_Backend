package com.example.sirh.modules.diplomas.controller;

import com.example.sirh.modules.diplomas.dto.EtablissementCreateUpdateRequest;
import com.example.sirh.modules.diplomas.dto.EtablissementDto;
import com.example.sirh.modules.diplomas.service.EtablissementService;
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
public class EtablissementControllerTest {

    @Mock
    private EtablissementService service;

    @InjectMocks
    private EtablissementController controller;

    private EtablissementDto dto;
    private EtablissementCreateUpdateRequest request;

    @BeforeEach
    void setUp() {
        dto = new EtablissementDto();
        dto.setId(1L);
        dto.setLibelle("TestEtab");

        request = new EtablissementCreateUpdateRequest();
        request.setLibelle("TestEtab");
    }

    @Test
    void shouldGetById() {
        when(service.findById(1L)).thenReturn(dto);

        EtablissementDto result = controller.getById(1L);

        assertNotNull(result);
        assertEquals("TestEtab", result.getLibelle());
        verify(service, times(1)).findById(1L);
    }

    @Test
    void shouldCreate() {
        when(service.create(any(EtablissementCreateUpdateRequest.class))).thenReturn(dto);

        EtablissementDto result = controller.create(request);

        assertNotNull(result);
        assertEquals("TestEtab", result.getLibelle());
        verify(service, times(1)).create(request);
    }

    @Test
    void shouldUpdate() {
        Long id = 1L;
        when(service.update(eq(id), any(EtablissementCreateUpdateRequest.class))).thenReturn(dto);

        EtablissementDto result = controller.update(id, request);

        assertNotNull(result);
        assertEquals("TestEtab", result.getLibelle());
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
