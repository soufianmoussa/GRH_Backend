package com.example.sirh.modules.organization.controller;

import com.example.sirh.modules.organization.dto.PosteTravailDTO;
import com.example.sirh.modules.organization.service.PosteTravailService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class PosteTravailControllerTest {

    @Mock
    private PosteTravailService service;

    @InjectMocks
    private PosteTravailController controller;

    private PosteTravailDTO dto;

    @BeforeEach
    void setUp() {
        dto = new PosteTravailDTO();
        dto.setId(1L);
    }

    @Test
    void shouldFindById() {
        when(service.findById(1L)).thenReturn(dto);

        ResponseEntity<PosteTravailDTO> response = controller.getById(1L);

        assertNotNull(response.getBody());
        assertEquals(1L, response.getBody().getId());
        verify(service, times(1)).findById(1L);
    }

    @Test
    void shouldCreate() {
        when(service.create(any(PosteTravailDTO.class))).thenReturn(dto);

        ResponseEntity<PosteTravailDTO> response = controller.create(dto);

        assertNotNull(response.getBody());
        assertEquals(1L, response.getBody().getId());
        verify(service, times(1)).create(dto);
    }

    @Test
    void shouldUpdate() {
        Long id = 1L;
        when(service.update(eq(id), any(PosteTravailDTO.class))).thenReturn(dto);

        ResponseEntity<PosteTravailDTO> response = controller.update(id, dto);

        assertNotNull(response.getBody());
        assertEquals(1L, response.getBody().getId());
        verify(service, times(1)).update(id, dto);
    }

    @Test
    void shouldDelete() {
        long id = 1L;
        doNothing().when(service).delete(id);

        ResponseEntity<Void> response = controller.delete(id);

        assertEquals(204, response.getStatusCode().value());
        verify(service, times(1)).delete(id);
    }
}
