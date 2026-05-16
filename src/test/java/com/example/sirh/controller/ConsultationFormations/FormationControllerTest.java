package com.example.sirh.controller.ConsultationFormations;

import com.example.sirh.criteria.ConsultationFormations.FormationCriteria;
import com.example.sirh.dto.ConsultationFormations.FormationCreateUpdateRequest;
import com.example.sirh.dto.ConsultationFormations.FormationDto;
import com.example.sirh.service.ConsultationFormations.FormationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockMultipartFile;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class FormationControllerTest {

    @Mock
    private FormationService service;

    @InjectMocks
    private FormationController controller;

    private FormationDto dto;
    private FormationCreateUpdateRequest request;

    @BeforeEach
    void setUp() {
        dto = new FormationDto();
        dto.setId(1L);

        request = new FormationCreateUpdateRequest();
    }

    @Test
    void shouldGetAll() {
        when(service.findAll(any(), any(Pageable.class))).thenReturn(new PageImpl<>(List.of(dto)));

        Page<FormationDto> result = controller.getAll(new FormationCriteria(), Pageable.unpaged());

        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        verify(service, times(1)).findAll(any(), any(Pageable.class));
    }

    @Test
    void shouldGetById() {
        when(service.findById(1L)).thenReturn(dto);

        FormationDto result = controller.getById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
        verify(service, times(1)).findById(1L);
    }

    @Test
    void shouldGetByMatricule() {
        when(service.findByMatricule("M123")).thenReturn(List.of(dto));

        List<FormationDto> result = controller.getByMatricule("M123");

        assertNotNull(result);
        assertEquals(1, result.size());
        verify(service, times(1)).findByMatricule("M123");
    }

    @Test
    void shouldCreate() {
        when(service.create(any(FormationCreateUpdateRequest.class))).thenReturn(dto);

        FormationDto result = controller.create(request);

        assertNotNull(result);
        verify(service, times(1)).create(request);
    }

    @Test
    void shouldUpdate() {
        when(service.update(eq(1L), any(FormationCreateUpdateRequest.class))).thenReturn(dto);

        FormationDto result = controller.update(1L, request);

        assertNotNull(result);
        verify(service, times(1)).update(1L, request);
    }

    @Test
    void shouldDelete() {
        doNothing().when(service).delete(1L);

        controller.delete(1L);

        verify(service, times(1)).delete(1L);
    }

    @Test
    void shouldUploadCertificate() {
        MockMultipartFile file = new MockMultipartFile("file", "test.pdf", "application/pdf", "content".getBytes());
        when(service.uploadCertificate(eq(1L), any())).thenReturn(dto);

        ResponseEntity<FormationDto> result = controller.uploadCertificate(1L, file);

        assertNotNull(result);
        assertEquals(1L, result.getBody().getId());
        verify(service, times(1)).uploadCertificate(1L, file);
    }

    @Test
    void shouldDeleteCertificate() {
        doNothing().when(service).deleteCertificate(1L);

        ResponseEntity<Void> result = controller.deleteCertificate(1L);

        assertNotNull(result);
        verify(service, times(1)).deleteCertificate(1L);
    }
}
