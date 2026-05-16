package com.example.sirh.modules.skills.controller;

import com.example.sirh.modules.skills.dto.MesCompetencesCreateUpdateRequest;
import com.example.sirh.modules.skills.dto.MesCompetencesDto;
import com.example.sirh.modules.skills.service.MesCompetencesService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class MesCompetencesControllerTest {

    @Mock
    private MesCompetencesService service;

    @InjectMocks
    private MesCompetencesController controller;

    private MesCompetencesDto dto;
    private MesCompetencesCreateUpdateRequest request;

    @BeforeEach
    void setUp() {
        dto = new MesCompetencesDto();
        dto.setId(1L);

        request = new MesCompetencesCreateUpdateRequest();
    }

    @Test
    void shouldFindById() {
        when(service.findById(1L)).thenReturn(dto);

        MesCompetencesDto response = controller.getById(1L);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        verify(service, times(1)).findById(1L);
    }

    @Test
    void shouldCreate() {
        when(service.create(any(MesCompetencesCreateUpdateRequest.class))).thenReturn(dto);

        MesCompetencesDto response = controller.create(request);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        verify(service, times(1)).create(request);
    }

    @Test
    void shouldUpdate() {
        Long id = 1L;
        when(service.update(eq(id), any(MesCompetencesCreateUpdateRequest.class))).thenReturn(dto);

        MesCompetencesDto response = controller.update(id, request);

        assertNotNull(response);
        assertEquals(1L, response.getId());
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
