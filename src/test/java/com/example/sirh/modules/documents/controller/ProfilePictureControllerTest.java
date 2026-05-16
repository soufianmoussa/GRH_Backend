package com.example.sirh.modules.documents.controller;

import com.example.sirh.modules.documents.dto.StoredFileDto;
import com.example.sirh.modules.documents.service.ProfilePictureService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockMultipartFile;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ProfilePictureControllerTest {

    @Mock
    private ProfilePictureService service;

    @InjectMocks
    private ProfilePictureController controller;

    private StoredFileDto dto;

    @BeforeEach
    void setUp() {
        dto = new StoredFileDto();
        dto.setId(1L);
    }

    @Test
    void shouldUpload() {
        MockMultipartFile file = new MockMultipartFile("file", "test.png", "image/png", "content".getBytes());
        when(service.upload(eq(1L), any())).thenReturn(dto);

        ResponseEntity<StoredFileDto> result = controller.upload(1L, file);

        assertNotNull(result);
        assertEquals(1L, result.getBody().getId());
        verify(service, times(1)).upload(1L, file);
    }

    @Test
    void shouldGet() {
        when(service.get(1L)).thenReturn(dto);

        ResponseEntity<StoredFileDto> result = controller.get(1L);

        assertNotNull(result);
        assertEquals(1L, result.getBody().getId());
        verify(service, times(1)).get(1L);
    }

    @Test
    void shouldDelete() {
        doNothing().when(service).delete(1L);

        ResponseEntity<Void> result = controller.delete(1L);

        assertNotNull(result);
        verify(service, times(1)).delete(1L);
    }
}
