package com.example.sirh.modules.communications.controller;

import com.example.sirh.modules.communications.dto.CommunicationCreateUpdateRequest;
import com.example.sirh.modules.communications.dto.CommunicationDto;
import com.example.sirh.modules.communications.service.CommunicationService;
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
public class CommunicationControllerTest {

    @Mock
    private CommunicationService service;

    @InjectMocks
    private CommunicationController controller;

    private CommunicationDto dto;
    private CommunicationCreateUpdateRequest request;

    @BeforeEach
    void setUp() {
        dto = new CommunicationDto();
        dto.setId(1L);
        dto.setEmail("test@example.com");
        dto.setTelephoneDomicile("123456789");

        request = new CommunicationCreateUpdateRequest();
        request.setAgentId(1L);
        request.setEmail("test@example.com");
        request.setTelephoneDomicile("123456789");
    }

    @Test
    void shouldGetById() {
        when(service.findById(1L)).thenReturn(dto);

        CommunicationDto result = controller.getById(1L);

        assertNotNull(result);
        assertEquals("test@example.com", result.getEmail());
        verify(service, times(1)).findById(1L);
    }

    @Test
    void shouldCreate() {
        when(service.create(any(CommunicationCreateUpdateRequest.class))).thenReturn(dto);

        CommunicationDto result = controller.create(request);

        assertNotNull(result);
        assertEquals("test@example.com", result.getEmail());
        verify(service, times(1)).create(request);
    }

    @Test
    void shouldUpdate() {
        Long id = 1L;
        when(service.update(eq(id), any(CommunicationCreateUpdateRequest.class))).thenReturn(dto);

        CommunicationDto result = controller.update(id, request);

        assertNotNull(result);
        assertEquals("test@example.com", result.getEmail());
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
