package com.example.sirh.modules.finance.controller;

import com.example.sirh.modules.finance.dto.CaisseRetraiteDto;
import com.example.sirh.modules.finance.service.CaisseRetraiteService;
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
public class CaisseRetraiteControllerTest {

    @Mock
    private CaisseRetraiteService service;

    @InjectMocks
    private CaisseRetraiteController controller;

    private CaisseRetraiteDto dto;

    @BeforeEach
    void setUp() {
        dto = new CaisseRetraiteDto();
        dto.setId(1L);
        dto.setMatricule("MAT123");
        dto.setCaisseCotisation("Caisse Test");
    }

    @Test
    void shouldGetById() {
        when(service.findById(1L)).thenReturn(dto);

        CaisseRetraiteDto result = controller.getById(1L);

        assertNotNull(result);
        assertEquals("Caisse Test", result.getCaisseCotisation());
        verify(service, times(1)).findById(1L);
    }

    @Test
    void shouldCreate() {
        when(service.save(any(CaisseRetraiteDto.class))).thenReturn(dto);

        CaisseRetraiteDto result = controller.create(dto);

        assertNotNull(result);
        assertEquals("Caisse Test", result.getCaisseCotisation());
        verify(service, times(1)).save(dto);
    }

    @Test
    void shouldUpdate() {
        Long id = 1L;
        when(service.update(eq(id), any(CaisseRetraiteDto.class))).thenReturn(dto);

        CaisseRetraiteDto result = controller.update(id, dto);

        assertNotNull(result);
        assertEquals("Caisse Test", result.getCaisseCotisation());
        verify(service, times(1)).update(id, dto);
    }

    @Test
    void shouldDelete() {
        long id = 1L;
        doNothing().when(service).delete(id);

        controller.delete(id);

        verify(service, times(1)).delete(id);
    }
}
