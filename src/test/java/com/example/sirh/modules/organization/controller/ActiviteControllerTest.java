package com.example.sirh.modules.organization.controller;

import com.example.sirh.modules.organization.dto.ActiviteCreateUpdateRequest;
import com.example.sirh.modules.organization.dto.ActiviteDTO;
import com.example.sirh.modules.organization.service.ActiviteService;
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
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ActiviteControllerTest {

    @Mock
    private ActiviteService service;

    @InjectMocks
    private ActiviteController controller;

    private ActiviteDTO dto;
    private ActiviteCreateUpdateRequest request;

    @BeforeEach
    void setUp() {
        dto = new ActiviteDTO();
        dto.setId(1L);

        request = new ActiviteCreateUpdateRequest();
        request.setDesignationObjet("Coder");
    }

    @Test
    void shouldFindById() {
        when(service.findById(1L)).thenReturn(dto);

        ResponseEntity<ActiviteDTO> response = controller.getById(1L);

        assertNotNull(response.getBody());
        assertEquals(1L, response.getBody().getId());
        verify(service, times(1)).findById(1L);
    }

    @Test
    void shouldCreate() {
        when(service.create(any(ActiviteCreateUpdateRequest.class))).thenReturn(dto);

        ResponseEntity<ActiviteDTO> response = controller.create(request);

        assertNotNull(response.getBody());
        assertEquals(1L, response.getBody().getId());
        verify(service, times(1)).create(request);
    }

    @Test
    void shouldUpdate() {
        Long id = 1L;
        when(service.update(eq(id), any(ActiviteCreateUpdateRequest.class))).thenReturn(dto);

        ResponseEntity<ActiviteDTO> response = controller.update(id, request);

        assertNotNull(response.getBody());
        assertEquals(1L, response.getBody().getId());
        verify(service, times(1)).update(id, request);
    }

    @Test
    void shouldDelete() {
        long id = 1L;
        doNothing().when(service).delete(id);

        ResponseEntity<Void> response = controller.delete(id);

        assertEquals(204, response.getStatusCode().value());
        verify(service, times(1)).delete(id);
    }
}
