package com.example.sirh.controller.gestionDesMaternite;

import com.example.sirh.dto.gestionDesMaternite.AccidentMaladieCreateUpdateRequest;
import com.example.sirh.dto.gestionDesMaternite.AccidentMaladieDto;
import com.example.sirh.service.gestionDesMaternite.AccidentMaladieService;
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
public class AccidentMaladieControllerTest {

    @Mock
    private AccidentMaladieService service;

    @InjectMocks
    private AccidentMaladieController controller;

    private AccidentMaladieDto dto;
    private AccidentMaladieCreateUpdateRequest request;

    @BeforeEach
    void setUp() {
        dto = new AccidentMaladieDto();
        dto.setId(1L);
        dto.setAgentId(1L);
        dto.setCategorieMaladie("TestMaladie");

        request = new AccidentMaladieCreateUpdateRequest();
        request.setAgentId(1L);
        request.setCategorieMaladie("TestMaladie");
    }

    @Test
    void shouldGetById() {
        when(service.findById(1L)).thenReturn(dto);

        AccidentMaladieDto result = controller.getById(1L);

        assertNotNull(result);
        assertEquals("TestMaladie", result.getCategorieMaladie());
        verify(service, times(1)).findById(1L);
    }

    @Test
    void shouldCreate() {
        when(service.create(any(AccidentMaladieCreateUpdateRequest.class))).thenReturn(dto);

        AccidentMaladieDto result = controller.create(request);

        assertNotNull(result);
        assertEquals("TestMaladie", result.getCategorieMaladie());
        verify(service, times(1)).create(request);
    }

    @Test
    void shouldUpdate() {
        Long id = 1L;
        when(service.update(eq(id), any(AccidentMaladieCreateUpdateRequest.class))).thenReturn(dto);

        AccidentMaladieDto result = controller.update(id, request);

        assertNotNull(result);
        assertEquals("TestMaladie", result.getCategorieMaladie());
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
