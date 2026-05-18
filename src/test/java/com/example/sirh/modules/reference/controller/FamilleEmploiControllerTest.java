package com.example.sirh.modules.reference.controller;

import com.example.sirh.modules.reference.dto.FamilleEmploiCreateUpdateRequest;
import com.example.sirh.modules.reference.dto.FamilleEmploiDto;
import com.example.sirh.modules.reference.service.FamilleEmploiService;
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
public class FamilleEmploiControllerTest {

    @Mock
    private FamilleEmploiService service;

    @InjectMocks
    private FamilleEmploiController controller;

    private FamilleEmploiDto dto;
    private FamilleEmploiCreateUpdateRequest request;

    @BeforeEach
    void setUp() {
        dto = new FamilleEmploiDto();
        dto.setId(1L);

        request = new FamilleEmploiCreateUpdateRequest();
        request.setFamillesEmploi("Famille Emploi 1");
    }

    @Test
    void shouldFindById() {
        when(service.findById(1L)).thenReturn(dto);

        FamilleEmploiDto response = controller.getById(1L);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        verify(service, times(1)).findById(1L);
    }

    @Test
    void shouldCreate() {
        when(service.create(any(FamilleEmploiCreateUpdateRequest.class))).thenReturn(dto);

        FamilleEmploiDto response = controller.create(request);

        assertNotNull(response);
        assertEquals(1L, response.getId());
        verify(service, times(1)).create(request);
    }

    @Test
    void shouldUpdate() {
        Long id = 1L;
        when(service.update(eq(id), any(FamilleEmploiCreateUpdateRequest.class))).thenReturn(dto);

        FamilleEmploiDto response = controller.update(id, request);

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
