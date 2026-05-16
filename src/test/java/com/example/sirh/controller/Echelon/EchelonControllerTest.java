package com.example.sirh.modules.career.controller;

import com.example.sirh.modules.career.dto.EchelonCreateUpdateRequest;
import com.example.sirh.modules.career.dto.EchelonDto;
import com.example.sirh.modules.career.service.EchelonService;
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
public class EchelonControllerTest {

    @Mock
    private EchelonService service;

    @InjectMocks
    private EchelonController controller;

    private EchelonDto dto;
    private EchelonCreateUpdateRequest request;

    @BeforeEach
    void setUp() {
        dto = new EchelonDto();
        dto.setId(1L);
        dto.setEchelon("TestEchelon");

        request = new EchelonCreateUpdateRequest();
        request.setEchelon("TestEchelon");
    }

    @Test
    void shouldGetById() {
        when(service.findById(1L)).thenReturn(dto);

        EchelonDto result = controller.getById(1L);

        assertNotNull(result);
        assertEquals("TestEchelon", result.getEchelon());
        verify(service, times(1)).findById(1L);
    }

    @Test
    void shouldCreate() {
        when(service.create(any(EchelonCreateUpdateRequest.class))).thenReturn(dto);

        EchelonDto result = controller.create(request);

        assertNotNull(result);
        assertEquals("TestEchelon", result.getEchelon());
        verify(service, times(1)).create(request);
    }

    @Test
    void shouldUpdate() {
        Long id = 1L;
        when(service.update(eq(id), any(EchelonCreateUpdateRequest.class))).thenReturn(dto);

        EchelonDto result = controller.update(id, request);

        assertNotNull(result);
        assertEquals("TestEchelon", result.getEchelon());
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
