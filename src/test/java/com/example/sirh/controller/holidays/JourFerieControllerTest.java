package com.example.sirh.modules.leave.controller;

import com.example.sirh.modules.leave.dto.JourFerieCreateUpdateRequest;
import com.example.sirh.modules.leave.dto.JourFerieDto;
import com.example.sirh.modules.leave.service.JourFerieService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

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
public class JourFerieControllerTest {

    @Mock
    private JourFerieService service;

    @InjectMocks
    private JourFerieController controller;

    private JourFerieDto dto;
    private JourFerieCreateUpdateRequest request;

    @BeforeEach
    void setUp() {
        dto = new JourFerieDto();
        dto.setId(1L);

        request = new JourFerieCreateUpdateRequest();
        request.setDate(LocalDate.of(2024, 1, 1));
    }

    @Test
    void shouldFindById() {
        when(service.findById(1L)).thenReturn(dto);

        ResponseEntity<JourFerieDto> response = controller.findById(1L);

        assertNotNull(response.getBody());
        assertEquals(1L, response.getBody().getId());
        verify(service, times(1)).findById(1L);
    }

    @Test
    void shouldCreate() {
        when(service.create(any(JourFerieCreateUpdateRequest.class))).thenReturn(dto);

        ResponseEntity<JourFerieDto> response = controller.create(request);

        assertNotNull(response.getBody());
        assertEquals(1L, response.getBody().getId());
        verify(service, times(1)).create(request);
    }

    @Test
    void shouldUpdate() {
        Long id = 1L;
        when(service.update(eq(id), any(JourFerieCreateUpdateRequest.class))).thenReturn(dto);

        ResponseEntity<JourFerieDto> response = controller.update(id, request);

        assertNotNull(response.getBody());
        assertEquals(1L, response.getBody().getId());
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
