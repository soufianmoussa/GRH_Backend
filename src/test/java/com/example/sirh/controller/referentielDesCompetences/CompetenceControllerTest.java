package com.example.sirh.controller.referentielDesCompetences;

import com.example.sirh.dto.referentielDesCompetences.CompetenceCreateUpdateRequest;
import com.example.sirh.dto.referentielDesCompetences.CompetenceDto;
import com.example.sirh.service.referentielDesCompetences.CompetenceService;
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
public class CompetenceControllerTest {

    @Mock
    private CompetenceService competenceService;

    @InjectMocks
    private CompetenceController competenceController;

    private CompetenceDto competenceDto;
    private CompetenceCreateUpdateRequest request;

    @BeforeEach
    void setUp() {
        competenceDto = new CompetenceDto();
        competenceDto.setId(1L);
        competenceDto.setCompetence("Java");
        competenceDto.setDescription("Dev Java");

        request = new CompetenceCreateUpdateRequest();
        request.setCompetence("Java");
        request.setDescription("Dev Java");
        request.setGroupeId(1L);
    }

    @Test
    void shouldGetCompetenceById() {
        when(competenceService.findById(1L)).thenReturn(competenceDto);

        CompetenceDto result = competenceController.getById(1L);

        assertNotNull(result);
        assertEquals("Java", result.getCompetence());
        verify(competenceService, times(1)).findById(1L);
    }

    @Test
    void shouldCreateCompetence() {
        when(competenceService.create(any(CompetenceCreateUpdateRequest.class))).thenReturn(competenceDto);

        CompetenceDto result = competenceController.create(request);

        assertNotNull(result);
        assertEquals("Java", result.getCompetence());
        verify(competenceService, times(1)).create(request);
    }

    @Test
    void shouldUpdateCompetence() {
        Long id = 1L;
        when(competenceService.update(eq(id), any(CompetenceCreateUpdateRequest.class))).thenReturn(competenceDto);

        CompetenceDto result = competenceController.update(id, request);

        assertNotNull(result);
        assertEquals("Java", result.getCompetence());
        verify(competenceService, times(1)).update(id, request);
    }

    @Test
    void shouldDeleteCompetence() {
        long id = 1L;
        doNothing().when(competenceService).delete(id);

        competenceController.delete(id);

        verify(competenceService, times(1)).delete(id);
    }
}
