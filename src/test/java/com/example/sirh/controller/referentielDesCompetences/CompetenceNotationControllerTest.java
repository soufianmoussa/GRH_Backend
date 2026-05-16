package com.example.sirh.controller.referentielDesCompetences;

import com.example.sirh.dto.referentielDesCompetences.CompetenceNotationCreateUpdateRequest;
import com.example.sirh.dto.referentielDesCompetences.CompetenceNotationDto;
import com.example.sirh.service.referentielDesCompetences.CompetenceNotationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.util.Collections;
import java.util.List;

import com.example.sirh.enums.NotationEnum;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class CompetenceNotationControllerTest {

    @Mock
    private CompetenceNotationService service;

    @InjectMocks
    private CompetenceNotationController controller;

    private CompetenceNotationDto dto;
    private CompetenceNotationCreateUpdateRequest request;

    @BeforeEach
    void setUp() {
        dto = new CompetenceNotationDto();
        dto.setId(1L);
        dto.setAgentId(1L);
        dto.setCompetenceId(1L);
        dto.setNotation(NotationEnum.UTILE);

        request = new CompetenceNotationCreateUpdateRequest();
        request.setAgentId(1L);
        request.setCompetenceId(1L);
        request.setNotation(NotationEnum.UTILE);
    }

    @Test
    void shouldSaveNotation() {
        when(service.saveNotation(any(CompetenceNotationCreateUpdateRequest.class))).thenReturn(dto);

        ResponseEntity<CompetenceNotationDto> response = controller.saveNotation(request);

        assertNotNull(response);
        assertEquals(201, response.getStatusCode().value());
        assertEquals(NotationEnum.UTILE, response.getBody().getNotation());
        verify(service, times(1)).saveNotation(request);
    }

    @Test
    void shouldGetNotationsByAgent() {
        when(service.getNotationsByAgent(1L)).thenReturn(Collections.singletonList(dto));

        ResponseEntity<List<CompetenceNotationDto>> response = controller.getNotationsByAgent(1L);

        assertNotNull(response);
        assertEquals(200, response.getStatusCode().value());
        assertEquals(1, response.getBody().size());
        assertEquals(NotationEnum.UTILE, response.getBody().get(0).getNotation());
        verify(service, times(1)).getNotationsByAgent(1L);
    }

    @Test
    void shouldDeleteNotation() {
        long id = 1L;
        doNothing().when(service).deleteNotation(id);

        ResponseEntity<Void> response = controller.deleteNotation(id);

        assertEquals(204, response.getStatusCode().value());
        verify(service, times(1)).deleteNotation(id);
    }
}
