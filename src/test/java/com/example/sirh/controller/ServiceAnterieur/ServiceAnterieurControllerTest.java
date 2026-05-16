package com.example.sirh.controller.ServiceAnterieur;

import com.example.sirh.dto.ServiceAnterieur.ServiceAnterieurCreateUpdateRequest;
import com.example.sirh.dto.ServiceAnterieur.ServiceAnterieurDto;
import com.example.sirh.service.ServiceAnterieur.ServiceAnterieurService;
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
public class ServiceAnterieurControllerTest {

    @Mock
    private ServiceAnterieurService service;

    @InjectMocks
    private ServiceAnterieurController controller;

    private ServiceAnterieurDto dto;
    private ServiceAnterieurCreateUpdateRequest request;

    @BeforeEach
    void setUp() {
        dto = new ServiceAnterieurDto();
        dto.setId(1L);
        dto.setLocalite("Paris");
        dto.setActivite("TestActivite");

        request = new ServiceAnterieurCreateUpdateRequest();
        request.setAgentId(1L);
        request.setLocalite("Paris");
        request.setActivite("TestActivite");
    }

    @Test
    void shouldGetById() {
        when(service.findById(1L)).thenReturn(dto);

        ServiceAnterieurDto result = controller.getById(1L);

        assertNotNull(result);
        assertEquals("Paris", result.getLocalite());
        verify(service, times(1)).findById(1L);
    }

    @Test
    void shouldCreate() {
        when(service.create(any(ServiceAnterieurCreateUpdateRequest.class))).thenReturn(dto);

        ServiceAnterieurDto result = controller.create(request);

        assertNotNull(result);
        assertEquals("Paris", result.getLocalite());
        verify(service, times(1)).create(request);
    }

    @Test
    void shouldUpdate() {
        Long id = 1L;
        when(service.update(eq(id), any(ServiceAnterieurCreateUpdateRequest.class))).thenReturn(dto);

        ServiceAnterieurDto result = controller.update(id, request);

        assertNotNull(result);
        assertEquals("Paris", result.getLocalite());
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
