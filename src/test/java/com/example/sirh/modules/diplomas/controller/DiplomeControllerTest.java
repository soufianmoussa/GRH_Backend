package com.example.sirh.modules.diplomas.controller;

import com.example.sirh.modules.diplomas.dto.DiplomeCreateUpdateRequest;
import com.example.sirh.modules.diplomas.dto.DiplomeDto;
import com.example.sirh.modules.diplomas.service.DiplomeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class DiplomeControllerTest {

    @Mock
    private DiplomeService service;

    @InjectMocks
    private DiplomeController controller;

    private DiplomeDto dto;
    private DiplomeCreateUpdateRequest request;

    @BeforeEach
    void setUp() {
        dto = new DiplomeDto();
        dto.setId(1L);
        dto.setAgentId(1L);

        request = new DiplomeCreateUpdateRequest();
        request.setAgentId(1L);
    }

    @Test
    void shouldGetById() {
        when(service.findById(1L)).thenReturn(dto);

        DiplomeDto result = controller.getById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getAgentId());
        verify(service, times(1)).findById(1L);
    }

    @Test
    void shouldCreate() {
        when(service.create(any(DiplomeCreateUpdateRequest.class))).thenReturn(dto);

        DiplomeDto result = controller.create(request);

        assertNotNull(result);
        assertEquals(1L, result.getAgentId());
        verify(service, times(1)).create(request);
    }

    @Test
    void shouldUpdate() {
        Long id = 1L;
        when(service.update(eq(id), any(DiplomeCreateUpdateRequest.class))).thenReturn(dto);

        DiplomeDto result = controller.update(id, request);

        assertNotNull(result);
        assertEquals(1L, result.getAgentId());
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
