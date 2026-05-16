package com.example.sirh.controller.demandesConges;

import com.example.sirh.dto.demandesConges.DemandeCongeCreateUpdateRequest;
import com.example.sirh.dto.demandesConges.DemandeCongeDto;
import com.example.sirh.service.demandesConges.DemandeCongeService;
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
public class DemandeCongeControllerTest {

    @Mock
    private DemandeCongeService service;

    @InjectMocks
    private DemandeCongeController controller;

    private DemandeCongeDto dto;
    private DemandeCongeCreateUpdateRequest request;

    @BeforeEach
    void setUp() {
        dto = new DemandeCongeDto();
        dto.setId(1L);

        request = new DemandeCongeCreateUpdateRequest();
        request.setAgentId(1L);
    }

    @Test
    void shouldFindById() {
        when(service.findById(1L)).thenReturn(dto);

        DemandeCongeDto response = controller.getById(1L);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        verify(service, times(1)).findById(1L);
    }

    @Test
    void shouldCreate() {
        when(service.create(any(DemandeCongeCreateUpdateRequest.class))).thenReturn(dto);

        DemandeCongeDto response = controller.create(request);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        verify(service, times(1)).create(request);
    }

    @Test
    void shouldUpdate() {
        Long id = 1L;
        when(service.update(eq(id), any(DemandeCongeCreateUpdateRequest.class))).thenReturn(dto);

        DemandeCongeDto response = controller.update(id, request);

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
