package com.example.sirh.modules.career.controller;

import com.example.sirh.modules.career.dto.AvancementCreateUpdateRequest;
import com.example.sirh.modules.career.dto.AvancementDto;
import com.example.sirh.modules.career.service.AvancementService;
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
public class AvancementControllerTest {

    @Mock
    private AvancementService service;

    @InjectMocks
    private AvancementController controller;

    private AvancementDto dto;
    private AvancementCreateUpdateRequest request;

    @BeforeEach
    void setUp() {
        dto = new AvancementDto();
        dto.setId(1L);
        dto.setEchelle("TestEchelle");
        dto.setEchelon("TestEchelon");
        dto.setDateEffet(LocalDate.of(2020, 1, 1));

        request = new AvancementCreateUpdateRequest();
        request.setAgentId(1L);
        request.setEchelle("TestEchelle");
        request.setEchelon("TestEchelon");
        request.setDateEffet(LocalDate.of(2020, 1, 1));
    }

    @Test
    void shouldGetById() {
        when(service.findById(1L)).thenReturn(dto);

        AvancementDto result = controller.getById(1L);

        assertNotNull(result);
        assertEquals("TestEchelle", result.getEchelle());
        verify(service, times(1)).findById(1L);
    }

    @Test
    void shouldCreate() {
        when(service.create(any(AvancementCreateUpdateRequest.class))).thenReturn(dto);

        AvancementDto result = controller.create(request);

        assertNotNull(result);
        assertEquals("TestEchelle", result.getEchelle());
        verify(service, times(1)).create(request);
    }

    @Test
    void shouldUpdate() {
        Long id = 1L;
        when(service.update(eq(id), any(AvancementCreateUpdateRequest.class))).thenReturn(dto);

        AvancementDto result = controller.update(id, request);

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
