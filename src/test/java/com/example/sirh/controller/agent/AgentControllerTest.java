package com.example.sirh.modules.agent.controller;

import com.example.sirh.modules.agent.dto.AgentDTO;
import com.example.sirh.modules.agent.service.AgentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class AgentControllerTest {

    @Mock
    private AgentService service;

    @InjectMocks
    private AgentController controller;

    private AgentDTO dto;

    @BeforeEach
    void setUp() {
        dto = new AgentDTO(
                1L, // id
                "12345", // matricule
                null, // dateTutorat
                null, // numEnfant
                "Test Nom", // nom
                "Test Prenom", // prenom
                null, // sexe
                null, // dateNaissance
                null, // nomTuteurAr
                null, // prenomTuteurAr
                null, // cin
                null, // pprTuteur
                null, // adresse
                null, // codePostal
                null // ville
        );
    }

    @Test
    void shouldGetById() {
        when(service.findById(1L)).thenReturn(dto);

        ResponseEntity<AgentDTO> response = controller.getById(1L);

        assertNotNull(response.getBody());
        assertEquals("12345", response.getBody().matricule());
        verify(service, times(1)).findById(1L);
    }

    @Test
    void shouldCreate() {
        when(service.create(any(AgentDTO.class))).thenReturn(dto);

        ResponseEntity<AgentDTO> response = controller.create(dto);

        assertNotNull(response.getBody());
        assertEquals("12345", response.getBody().matricule());
        verify(service, times(1)).create(dto);
    }

    @Test
    void shouldUpdate() {
        Long id = 1L;
        when(service.update(eq(id), any(AgentDTO.class))).thenReturn(dto);

        ResponseEntity<AgentDTO> response = controller.update(id, dto);

        assertNotNull(response.getBody());
        assertEquals("12345", response.getBody().matricule());
        verify(service, times(1)).update(id, dto);
    }

    @Test
    void shouldFindAll() {
        when(service.findAll()).thenReturn(List.of(dto));

        ResponseEntity<List<AgentDTO>> response = controller.findAll();

        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().size());
        verify(service, times(1)).findAll();
    }

    @Test
    void shouldDelete() {
        long id = 1L;
        doNothing().when(service).delete(id);

        controller.delete(id);

        verify(service, times(1)).delete(id);
    }
}
