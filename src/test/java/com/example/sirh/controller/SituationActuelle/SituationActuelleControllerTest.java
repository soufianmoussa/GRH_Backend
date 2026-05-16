package com.example.sirh.controller.SituationActuelle;

import com.example.sirh.criteria.SituationActuelle.SituationActuelleCriteria;
import com.example.sirh.dto.SituationActuelle.SituationActuelleCreateUpdateRequest;
import com.example.sirh.dto.SituationActuelle.SituationActuelleDto;
import com.example.sirh.service.SituationActuelle.SituationActuelleService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class SituationActuelleControllerTest {

    @Mock
    private SituationActuelleService service;

    @InjectMocks
    private SituationActuelleController controller;

    private SituationActuelleDto dto;
    private SituationActuelleCreateUpdateRequest request;

    @BeforeEach
    void setUp() {
        dto = new SituationActuelleDto();
        dto.setId(1L);

        request = new SituationActuelleCreateUpdateRequest();
    }

    @Test
    void shouldGetAll() {
        when(service.findAll(any(), any(Pageable.class))).thenReturn(new PageImpl<>(List.of(dto)));

        Page<SituationActuelleDto> result = controller.getAll(new SituationActuelleCriteria(), Pageable.unpaged());

        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        verify(service, times(1)).findAll(any(), any(Pageable.class));
    }

    @Test
    void shouldGetById() {
        when(service.findById(1L)).thenReturn(dto);

        SituationActuelleDto result = controller.getById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        verify(service, times(1)).findById(1L);
    }

    @Test
    void shouldCreate() {
        when(service.create(any(SituationActuelleCreateUpdateRequest.class))).thenReturn(dto);

        SituationActuelleDto result = controller.create(request);

        assertNotNull(result);
        verify(service, times(1)).create(request);
    }

    @Test
    void shouldUpdate() {
        when(service.update(eq(1L), any(SituationActuelleCreateUpdateRequest.class))).thenReturn(dto);

        SituationActuelleDto result = controller.update(1L, request);

        assertNotNull(result);
        verify(service, times(1)).update(1L, request);
    }

    @Test
    void shouldDelete() {
        doNothing().when(service).delete(1L);

        controller.delete(1L);

        verify(service, times(1)).delete(1L);
    }
}
