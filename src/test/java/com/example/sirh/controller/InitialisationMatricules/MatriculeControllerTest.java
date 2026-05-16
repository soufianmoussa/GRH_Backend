package com.example.sirh.controller.InitialisationMatricules;

import com.example.sirh.dto.InitialisationMatricules.MatriculeCreateUpdateRequest;
import com.example.sirh.dto.InitialisationMatricules.MatriculeDto;
import com.example.sirh.service.InitialisationMatricules.MatriculeService;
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
public class MatriculeControllerTest {

    @Mock
    private MatriculeService service;

    @InjectMocks
    private MatriculeController controller;

    private MatriculeDto dto;
    private MatriculeCreateUpdateRequest request;

    @BeforeEach
    void setUp() {
        dto = new MatriculeDto();
        dto.setId(1L);
        dto.setMatricule("MAT123");
        dto.setDomaine("IT");

        request = new MatriculeCreateUpdateRequest();
        request.setMatricule("MAT123");
        request.setDomaine("IT");
    }

    @Test
    void shouldGetById() {
        when(service.findById(1L)).thenReturn(dto);

        MatriculeDto result = controller.getById(1L);

        assertNotNull(result);
        assertEquals("MAT123", result.getMatricule());
        verify(service, times(1)).findById(1L);
    }

    @Test
    void shouldCreate() {
        when(service.create(any(MatriculeCreateUpdateRequest.class))).thenReturn(dto);

        MatriculeDto result = controller.create(request);

        assertNotNull(result);
        assertEquals("MAT123", result.getMatricule());
        verify(service, times(1)).create(request);
    }

    @Test
    void shouldUpdate() {
        Long id = 1L;
        when(service.update(eq(id), any(MatriculeCreateUpdateRequest.class))).thenReturn(dto);

        MatriculeDto result = controller.update(id, request);

        assertNotNull(result);
        assertEquals("MAT123", result.getMatricule());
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
