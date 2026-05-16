package com.example.sirh.modules.finance.controller;

import com.example.sirh.modules.finance.dto.PretFinancierCreateUpdateRequest;
import com.example.sirh.modules.finance.dto.PretFinancierDto;
import com.example.sirh.modules.finance.service.PretFinancierService;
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
public class PretFinancierControllerTest {

    @Mock
    private PretFinancierService service;

    @InjectMocks
    private PretFinancierController controller;

    private PretFinancierDto dto;
    private PretFinancierCreateUpdateRequest request;

    @BeforeEach
    void setUp() {
        dto = new PretFinancierDto();
        dto.setId(1L);
        dto.setTypePret("TestType");
        dto.setMontant(BigDecimal.valueOf(1000));

        request = new PretFinancierCreateUpdateRequest();
        request.setAgentId(1L);
        request.setTypePret("TestType");
        request.setMontant(BigDecimal.valueOf(1000));
    }

    @Test
    void shouldGetById() {
        when(service.findById(1L)).thenReturn(dto);

        PretFinancierDto result = controller.getById(1L);

        assertNotNull(result);
        assertEquals("TestType", result.getTypePret());
        assertEquals(BigDecimal.valueOf(1000), result.getMontant());
        verify(service, times(1)).findById(1L);
    }

    @Test
    void shouldCreate() {
        when(service.create(any(PretFinancierCreateUpdateRequest.class))).thenReturn(dto);

        PretFinancierDto result = controller.create(request);

        assertNotNull(result);
        assertEquals("TestType", result.getTypePret());
        verify(service, times(1)).create(request);
    }

    @Test
    void shouldUpdate() {
        Long id = 1L;
        when(service.update(eq(id), any(PretFinancierCreateUpdateRequest.class))).thenReturn(dto);

        PretFinancierDto result = controller.update(id, request);

        assertNotNull(result);
        assertEquals("TestType", result.getTypePret());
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
