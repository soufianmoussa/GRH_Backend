package com.example.sirh.modules.diplomas.controller;

import com.example.sirh.modules.diplomas.dto.SpecialiteCreateUpdateRequest;
import com.example.sirh.modules.diplomas.dto.SpecialiteDto;
import com.example.sirh.modules.diplomas.service.SpecialiteService;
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
public class SpecialiteControllerTest {

    @Mock
    private SpecialiteService service;

    @InjectMocks
    private SpecialiteController controller;

    private SpecialiteDto dto;
    private SpecialiteCreateUpdateRequest request;

    @BeforeEach
    void setUp() {
        dto = new SpecialiteDto();
        dto.setId(1L);
        dto.setLibelle("TestSpecialite");

        request = new SpecialiteCreateUpdateRequest();
        request.setLibelle("TestSpecialite");
    }

    @Test
    void shouldGetById() {
        when(service.findById(1L)).thenReturn(dto);

        SpecialiteDto result = controller.getById(1L);

        assertNotNull(result);
        assertEquals("TestSpecialite", result.getLibelle());
        verify(service, times(1)).findById(1L);
    }

    @Test
    void shouldCreate() {
        when(service.create(any(SpecialiteCreateUpdateRequest.class))).thenReturn(dto);

        SpecialiteDto result = controller.create(request);

        assertNotNull(result);
        assertEquals("TestSpecialite", result.getLibelle());
        verify(service, times(1)).create(request);
    }

    @Test
    void shouldUpdate() {
        Long id = 1L;
        when(service.update(eq(id), any(SpecialiteCreateUpdateRequest.class))).thenReturn(dto);

        SpecialiteDto result = controller.update(id, request);

        assertNotNull(result);
        assertEquals("TestSpecialite", result.getLibelle());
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
