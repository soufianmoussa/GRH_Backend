package com.example.sirh.controller.gestionDesAbsences;

import com.example.sirh.dto.gestionDesAbsences.CongeAbsenceCreateUpdateRequest;
import com.example.sirh.dto.gestionDesAbsences.CongeAbsenceDto;
import com.example.sirh.service.gestionDesAbsences.CongeAbsenceService;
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
public class CongeAbsenceControllerTest {

    @Mock
    private CongeAbsenceService service;

    @InjectMocks
    private CongeAbsenceController controller;

    private CongeAbsenceDto dto;
    private CongeAbsenceCreateUpdateRequest request;

    @BeforeEach
    void setUp() {
        dto = new CongeAbsenceDto();
        dto.setId(1L);

        request = new CongeAbsenceCreateUpdateRequest();
    }

    @Test
    void shouldFindById() {
        when(service.findById(1L)).thenReturn(dto);

        CongeAbsenceDto response = controller.getById(1L);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        verify(service, times(1)).findById(1L);
    }

    @Test
    void shouldCreate() {
        when(service.create(any(CongeAbsenceCreateUpdateRequest.class))).thenReturn(dto);

        CongeAbsenceDto response = controller.create(request);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        verify(service, times(1)).create(request);
    }

    @Test
    void shouldUpdate() {
        Long id = 1L;
        when(service.update(eq(id), any(CongeAbsenceCreateUpdateRequest.class))).thenReturn(dto);

        CongeAbsenceDto response = controller.update(id, request);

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
