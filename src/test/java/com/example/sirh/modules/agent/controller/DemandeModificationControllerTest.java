package com.example.sirh.modules.agent.controller;

import com.example.sirh.modules.agent.dto.DemandeModificationDto;
import com.example.sirh.modules.agent.enums.StatutModification;
import com.example.sirh.modules.agent.enums.TypeModification;
import com.example.sirh.modules.agent.service.DemandeModificationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockMultipartFile;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class DemandeModificationControllerTest {

    @Mock
    private DemandeModificationService service;

    @InjectMocks
    private DemandeModificationController controller;

    private DemandeModificationDto dto;
    private MockMultipartFile file;

    @BeforeEach
    void setUp() {
        dto = DemandeModificationDto.builder()
                .id(1L)
                .agentId(1L)
                .type(TypeModification.BANCAIRE)
                .statut(StatutModification.EN_ATTENTE)
                .payload("{}")
                .build();
                
        file = new MockMultipartFile("file", "test.pdf", "application/pdf", "test data".getBytes());
    }

    @Test
    void shouldFindById() {
        when(service.findById(1L)).thenReturn(dto);

        ResponseEntity<DemandeModificationDto> response = controller.getById(1L);

        assertNotNull(response.getBody());
        assertEquals(TypeModification.BANCAIRE, response.getBody().getType());
        verify(service, times(1)).findById(1L);
    }

    @Test
    void shouldSubmit() {
        when(service.submit(any(), any(), any())).thenReturn(dto);

        ResponseEntity<DemandeModificationDto> response = controller.submit(TypeModification.BANCAIRE, "{}", file);

        assertNotNull(response.getBody());
        assertEquals(TypeModification.BANCAIRE, response.getBody().getType());
        verify(service, times(1)).submit(TypeModification.BANCAIRE, "{}", file);
    }

    @Test
    void shouldApprove() {
        Long id = 1L;
        when(service.approve(eq(id), any())).thenReturn(dto);

        ResponseEntity<DemandeModificationDto> response = controller.approve(id, java.util.Map.of("commentaire", "OK"));

        assertNotNull(response.getBody());
        verify(service, times(1)).approve(id, "OK");
    }

    @Test
    void shouldReject() {
        Long id = 1L;
        when(service.reject(eq(id), any())).thenReturn(dto);

        ResponseEntity<DemandeModificationDto> response = controller.reject(id, java.util.Map.of("commentaire", "NOK"));

        assertNotNull(response.getBody());
        verify(service, times(1)).reject(id, "NOK");
    }

    @Test
    void shouldFindAll() {
        when(service.findAll()).thenReturn(List.of(dto));

        ResponseEntity<List<DemandeModificationDto>> response = controller.all();

        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().size());
        verify(service, times(1)).findAll();
    }
}
