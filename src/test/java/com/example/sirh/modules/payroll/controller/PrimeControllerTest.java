package com.example.sirh.modules.payroll.controller;

import com.example.sirh.modules.payroll.dto.PrimeCreateUpdateRequest;
import com.example.sirh.modules.payroll.dto.PrimeDto;
import com.example.sirh.modules.payroll.service.PrimeService;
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
public class PrimeControllerTest {

    @Mock
    private PrimeService service;

    @InjectMocks
    private PrimeController controller;

    private PrimeDto dto;
    private PrimeCreateUpdateRequest request;

    @BeforeEach
    void setUp() {
        dto = new PrimeDto();
        dto.setId(1L);
        dto.setAgentId(1L);
        dto.setPrimeBase(new BigDecimal("1000.00"));

        request = new PrimeCreateUpdateRequest();
        request.setAgentId(1L);
        request.setPrimeBase(new BigDecimal("1000.00"));
    }

    @Test
    void shouldGetById() {
        when(service.findById(1L)).thenReturn(dto);

        PrimeDto result = controller.getById(1L);

        assertNotNull(result);
        assertEquals(new BigDecimal("1000.00"), result.getPrimeBase());
        verify(service, times(1)).findById(1L);
    }

    @Test
    void shouldCreate() {
        when(service.create(any(PrimeCreateUpdateRequest.class))).thenReturn(dto);

        PrimeDto result = controller.create(request);

        assertNotNull(result);
        assertEquals(new BigDecimal("1000.00"), result.getPrimeBase());
        verify(service, times(1)).create(request);
    }

    @Test
    void shouldUpdate() {
        Long id = 1L;
        when(service.update(eq(id), any(PrimeCreateUpdateRequest.class))).thenReturn(dto);

        PrimeDto result = controller.update(id, request);

        assertNotNull(result);
        assertEquals(new BigDecimal("1000.00"), result.getPrimeBase());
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
