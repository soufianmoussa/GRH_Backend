package com.example.sirh.modules.career.controller;

import com.example.sirh.modules.career.dto.EchelleCreateUpdateRequest;
import com.example.sirh.modules.career.dto.EchelleDto;
import com.example.sirh.modules.career.service.EchelleService;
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
public class EchelleControllerTest {

    @Mock
    private EchelleService service;

    @InjectMocks
    private EchelleController controller;

    private EchelleDto dto;
    private EchelleCreateUpdateRequest request;

    @BeforeEach
    void setUp() {
        dto = new EchelleDto();
        dto.setId(1L);
        dto.setEchelle("TestEchelle");

        request = new EchelleCreateUpdateRequest();
        request.setEchelle("TestEchelle");
    }

    @Test
    void shouldGetById() {
        when(service.findById(1L)).thenReturn(dto);

        EchelleDto result = controller.getById(1L);

        assertNotNull(result);
        assertEquals("TestEchelle", result.getEchelle());
        verify(service, times(1)).findById(1L);
    }

    @Test
    void shouldCreate() {
        when(service.create(any(EchelleCreateUpdateRequest.class))).thenReturn(dto);

        EchelleDto result = controller.create(request);

        assertNotNull(result);
        assertEquals("TestEchelle", result.getEchelle());
        verify(service, times(1)).create(request);
    }

    @Test
    void shouldUpdate() {
        Long id = 1L;
        when(service.update(eq(id), any(EchelleCreateUpdateRequest.class))).thenReturn(dto);

        EchelleDto result = controller.update(id, request);

        assertNotNull(result);
        assertEquals("TestEchelle", result.getEchelle());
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
