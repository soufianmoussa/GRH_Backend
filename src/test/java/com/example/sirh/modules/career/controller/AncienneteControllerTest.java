package com.example.sirh.modules.career.controller;

import com.example.sirh.modules.career.dto.AncienneteCreateUpdateRequest;
import com.example.sirh.modules.career.dto.AncienneteDto;
import com.example.sirh.modules.career.service.AncienneteService;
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
public class AncienneteControllerTest {

    @Mock
    private AncienneteService service;

    @InjectMocks
    private AncienneteController controller;

    private AncienneteDto dto;
    private AncienneteCreateUpdateRequest request;

    @BeforeEach
    void setUp() {
        dto = new AncienneteDto();
        dto.setId(1L);
        dto.setAdmin(LocalDate.of(2020, 1, 1));
        dto.setCadre(LocalDate.of(2021, 1, 1));

        request = new AncienneteCreateUpdateRequest();
        request.setAgentId(1L);
        request.setAdmin(LocalDate.of(2020, 1, 1));
        request.setCadre(LocalDate.of(2021, 1, 1));
    }

    @Test
    void shouldGetById() {
        when(service.findById(1L)).thenReturn(dto);

        AncienneteDto result = controller.getById(1L);

        assertNotNull(result);
        assertEquals(LocalDate.of(2020, 1, 1), result.getAdmin());
        verify(service, times(1)).findById(1L);
    }

    @Test
    void shouldCreate() {
        when(service.create(any(AncienneteCreateUpdateRequest.class))).thenReturn(dto);

        AncienneteDto result = controller.create(request);

        assertNotNull(result);
        assertEquals(LocalDate.of(2020, 1, 1), result.getAdmin());
        verify(service, times(1)).create(request);
    }

    @Test
    void shouldUpdate() {
        Long id = 1L;
        when(service.update(eq(id), any(AncienneteCreateUpdateRequest.class))).thenReturn(dto);

        AncienneteDto result = controller.update(id, request);

        assertNotNull(result);
        assertEquals(LocalDate.of(2020, 1, 1), result.getAdmin());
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
