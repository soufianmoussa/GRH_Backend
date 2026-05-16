package com.example.sirh.controller.referentielDesCompetences;

import com.example.sirh.dto.referentielDesCompetences.GroupeCompetenceCreateUpdateRequest;
import com.example.sirh.dto.referentielDesCompetences.GroupeCompetenceDto;
import com.example.sirh.service.referentielDesCompetences.GroupeCompetenceService;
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
public class GroupeCompetenceControllerTest {

    @Mock
    private GroupeCompetenceService service;

    @InjectMocks
    private GroupeCompetenceController controller;

    private GroupeCompetenceDto dto;
    private GroupeCompetenceCreateUpdateRequest request;

    @BeforeEach
    void setUp() {
        dto = new GroupeCompetenceDto();
        dto.setId(1L);
        dto.setName("IT");

        request = new GroupeCompetenceCreateUpdateRequest();
        request.setName("IT");
    }

    @Test
    void shouldGetById() {
        when(service.findById(1L)).thenReturn(dto);

        GroupeCompetenceDto result = controller.getById(1L);

        assertNotNull(result);
        assertEquals("IT", result.getName());
        verify(service, times(1)).findById(1L);
    }

    @Test
    void shouldCreate() {
        when(service.create(any(GroupeCompetenceCreateUpdateRequest.class))).thenReturn(dto);

        GroupeCompetenceDto result = controller.create(request);

        assertNotNull(result);
        assertEquals("IT", result.getName());
        verify(service, times(1)).create(request);
    }

    @Test
    void shouldUpdate() {
        Long id = 1L;
        when(service.update(eq(id), any(GroupeCompetenceCreateUpdateRequest.class))).thenReturn(dto);

        GroupeCompetenceDto result = controller.update(id, request);

        assertNotNull(result);
        assertEquals("IT", result.getName());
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
