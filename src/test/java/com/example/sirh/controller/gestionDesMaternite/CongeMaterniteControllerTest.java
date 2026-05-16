package com.example.sirh.controller.gestionDesMaternite;

import com.example.sirh.dto.gestionDesMaternite.CongeMaterniteCreateUpdateRequest;
import com.example.sirh.dto.gestionDesMaternite.CongeMaterniteDto;
import com.example.sirh.service.gestionDesMaternite.CongeMaterniteService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class CongeMaterniteControllerTest {

    @Mock
    private CongeMaterniteService service;

    @InjectMocks
    private CongeMaterniteController controller;

    private CongeMaterniteDto dto;
    private CongeMaterniteCreateUpdateRequest request;

    @BeforeEach
    void setUp() {
        dto = new CongeMaterniteDto();
        dto.setId(1L);
        dto.setAgentId(1L);

        request = new CongeMaterniteCreateUpdateRequest();
        request.setAgentId(1L);
    }

    @Test
    void shouldGetById() {
        when(service.findById(1L)).thenReturn(dto);

        CongeMaterniteDto result = controller.getById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getAgentId());
        verify(service, times(1)).findById(1L);
    }

    @Test
    void shouldCreate() {
        when(service.create(any(CongeMaterniteCreateUpdateRequest.class))).thenReturn(dto);

        CongeMaterniteDto result = controller.create(request);

        assertNotNull(result);
        assertEquals(1L, result.getAgentId());
        verify(service, times(1)).create(request);
    }

    @Test
    void shouldUpdate() {
        Long id = 1L;
        when(service.update(eq(id), any(CongeMaterniteCreateUpdateRequest.class))).thenReturn(dto);

        CongeMaterniteDto result = controller.update(id, request);

        assertNotNull(result);
        assertEquals(1L, result.getAgentId());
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
