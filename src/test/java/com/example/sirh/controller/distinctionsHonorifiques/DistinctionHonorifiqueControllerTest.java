package com.example.sirh.controller.distinctionsHonorifiques;

import com.example.sirh.dto.distinctionsHonorifiques.DistinctionHonorifiqueDto;
import com.example.sirh.service.distinctionsHonorifiques.DistinctionHonorifiqueService;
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
public class DistinctionHonorifiqueControllerTest {

    @Mock
    private DistinctionHonorifiqueService service;

    @InjectMocks
    private DistinctionHonorifiqueController controller;

    private DistinctionHonorifiqueDto dto;

    @BeforeEach
    void setUp() {
        dto = new DistinctionHonorifiqueDto();
        dto.setId(1L);
        dto.setMatricule("MAT123");
        dto.setDistinction("Test Distinction");
        dto.setDateEffet(LocalDate.of(2023, 1, 1));
    }

    @Test
    void shouldGetById() {
        when(service.findById(1L)).thenReturn(dto);

        DistinctionHonorifiqueDto result = controller.getById(1L);

        assertNotNull(result);
        assertEquals("Test Distinction", result.getDistinction());
        verify(service, times(1)).findById(1L);
    }

    @Test
    void shouldCreate() {
        when(service.save(any(DistinctionHonorifiqueDto.class))).thenReturn(dto);

        DistinctionHonorifiqueDto result = controller.create(dto);

        assertNotNull(result);
        assertEquals("Test Distinction", result.getDistinction());
        verify(service, times(1)).save(dto);
    }

    @Test
    void shouldUpdate() {
        Long id = 1L;
        when(service.update(eq(id), any(DistinctionHonorifiqueDto.class))).thenReturn(dto);

        DistinctionHonorifiqueDto result = controller.update(id, dto);

        assertNotNull(result);
        assertEquals("Test Distinction", result.getDistinction());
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
