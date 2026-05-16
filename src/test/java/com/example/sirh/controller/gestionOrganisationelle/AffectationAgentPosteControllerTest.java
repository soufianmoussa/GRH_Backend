package com.example.sirh.controller.gestionOrganisationelle;

import com.example.sirh.dto.gestionOrganisationelle.AffectationAgentPosteCreateRequest;
import com.example.sirh.dto.gestionOrganisationelle.AffectationAgentPosteDto;
import com.example.sirh.dto.gestionOrganisationelle.AffectationAgentPosteUpdateRequest;
import com.example.sirh.dto.gestionOrganisationelle.CloseAffectationRequest;
import com.example.sirh.service.gestionOrganisationelle.AffectationAgentPosteService;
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
public class AffectationAgentPosteControllerTest {

    @Mock
    private AffectationAgentPosteService service;

    @InjectMocks
    private AffectationAgentPosteController controller;

    private AffectationAgentPosteDto dto;
    private AffectationAgentPosteCreateRequest createRequest;
    private AffectationAgentPosteUpdateRequest updateRequest;
    private CloseAffectationRequest closeRequest;

    @BeforeEach
    void setUp() {
        dto = new AffectationAgentPosteDto();
        dto.setId(1L);
        dto.setDateDebut(LocalDate.of(2023, 1, 1));
        dto.setMotif("Test Motif");

        createRequest = new AffectationAgentPosteCreateRequest();
        createRequest.setAgentId(1L);
        createRequest.setPosteId(1L);
        createRequest.setDateDebut(LocalDate.of(2023, 1, 1));
        createRequest.setMotif("Test Motif");

        updateRequest = new AffectationAgentPosteUpdateRequest();
        updateRequest.setDateDebut(LocalDate.of(2023, 1, 1));
        updateRequest.setMotif("Updated Motif");

        closeRequest = new CloseAffectationRequest();
        closeRequest.setDateFin(LocalDate.of(2023, 12, 31));
        closeRequest.setMotif("Close Motif");
    }

    @Test
    void shouldGetById() {
        when(service.findById(1L)).thenReturn(dto);

        AffectationAgentPosteDto result = controller.getById(1L);

        assertNotNull(result);
        assertEquals("Test Motif", result.getMotif());
        verify(service, times(1)).findById(1L);
    }

    @Test
    void shouldCreate() {
        when(service.create(any(AffectationAgentPosteCreateRequest.class))).thenReturn(dto);

        AffectationAgentPosteDto result = controller.create(createRequest);

        assertNotNull(result);
        assertEquals("Test Motif", result.getMotif());
        verify(service, times(1)).create(createRequest);
    }

    @Test
    void shouldUpdate() {
        Long id = 1L;
        when(service.update(eq(id), any(AffectationAgentPosteUpdateRequest.class))).thenReturn(dto);

        AffectationAgentPosteDto result = controller.update(id, updateRequest);

        assertNotNull(result);
        verify(service, times(1)).update(id, updateRequest);
    }

    @Test
    void shouldClose() {
        Long id = 1L;
        when(service.close(eq(id), any(CloseAffectationRequest.class))).thenReturn(dto);

        AffectationAgentPosteDto result = controller.close(id, closeRequest);

        assertNotNull(result);
        verify(service, times(1)).close(id, closeRequest);
    }

    @Test
    void shouldDelete() {
        long id = 1L;
        doNothing().when(service).delete(id);

        controller.delete(id);

        verify(service, times(1)).delete(id);
    }
}
