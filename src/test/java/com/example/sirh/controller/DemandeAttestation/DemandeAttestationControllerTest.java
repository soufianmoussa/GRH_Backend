package com.example.sirh.controller.DemandeAttestation;

import com.example.sirh.dto.DemandeAttestation.DemandeAttestationCreateUpdateRequest;
import com.example.sirh.dto.DemandeAttestation.DemandeAttestationDto;
import com.example.sirh.service.DemandeAttestation.DemandeAttestationService;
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
public class DemandeAttestationControllerTest {

    @Mock
    private DemandeAttestationService service;

    @InjectMocks
    private DemandeAttestationController controller;

    private DemandeAttestationDto dto;
    private DemandeAttestationCreateUpdateRequest request;

    @BeforeEach
    void setUp() {
        dto = new DemandeAttestationDto();
        dto.setId(1L);
        dto.setMatricule("12345");
        dto.setType("Travail");
        dto.setDateCreation(LocalDate.of(2023, 1, 1));

        request = new DemandeAttestationCreateUpdateRequest();
        request.setMatricule("12345");
        request.setType("Travail");
        request.setDateCreation(LocalDate.of(2023, 1, 1));
    }

    @Test
    void shouldGetById() {
        when(service.findById(1L)).thenReturn(dto);

        DemandeAttestationDto result = controller.getById(1L);

        assertNotNull(result);
        assertEquals("Travail", result.getType());
        verify(service, times(1)).findById(1L);
    }

    @Test
    void shouldCreate() {
        when(service.create(any(DemandeAttestationCreateUpdateRequest.class))).thenReturn(dto);

        DemandeAttestationDto result = controller.create(request);

        assertNotNull(result);
        assertEquals("Travail", result.getType());
        verify(service, times(1)).create(request);
    }

    @Test
    void shouldUpdate() {
        Long id = 1L;
        when(service.update(eq(id), any(DemandeAttestationCreateUpdateRequest.class))).thenReturn(dto);

        DemandeAttestationDto result = controller.update(id, request);

        assertNotNull(result);
        assertEquals("Travail", result.getType());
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
