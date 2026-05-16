package com.example.sirh.modules.documents.controller;

import com.example.sirh.modules.documents.dto.StoredFileDto;
import com.example.sirh.modules.documents.enums.FileCategory;
import com.example.sirh.modules.documents.service.LeaveDocumentService;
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
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class LeaveDocumentControllerTest {

    @Mock
    private LeaveDocumentService service;

    @InjectMocks
    private LeaveDocumentController controller;

    private StoredFileDto dto;

    @BeforeEach
    void setUp() {
        dto = new StoredFileDto();
        dto.setId(1L);
    }

    @Test
    void shouldUpload() {
        MockMultipartFile file = new MockMultipartFile("file", "test.pdf", "application/pdf", "content".getBytes());
        when(service.upload(eq(1L), eq(FileCategory.LEAVE_ATTACHMENT), any())).thenReturn(dto);

        ResponseEntity<StoredFileDto> result = controller.upload(1L, FileCategory.LEAVE_ATTACHMENT, file);

        assertNotNull(result);
        assertEquals(1L, result.getBody().getId());
        verify(service, times(1)).upload(1L, FileCategory.LEAVE_ATTACHMENT, file);
    }

    @Test
    void shouldGetByDemande() {
        when(service.getByDemande(1L)).thenReturn(List.of(dto));

        ResponseEntity<List<StoredFileDto>> result = controller.getByDemande(1L);

        assertNotNull(result);
        assertEquals(1, result.getBody().size());
        verify(service, times(1)).getByDemande(1L);
    }

    @Test
    void shouldDelete() {
        doNothing().when(service).delete(1L);

        ResponseEntity<Void> result = controller.delete(1L);

        assertNotNull(result);
        verify(service, times(1)).delete(1L);
    }
}
