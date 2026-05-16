package com.example.sirh.modules.career.service;

import com.example.sirh.modules.auth.service.ISecurityScopeService;
import com.example.sirh.modules.career.dto.NoteAnnuelleCreateUpdateRequest;
import com.example.sirh.modules.career.dto.NoteAnnuelleDto;
import com.example.sirh.modules.career.entity.NoteAnnuelleEntity;
import com.example.sirh.shared.exception.ResourceNotFoundException;
import com.example.sirh.modules.career.mapper.NoteAnnuelleMapper;
import com.example.sirh.modules.career.repository.NoteAnnuelleRepository;
import com.example.sirh.modules.career.service.impl.NoteAnnuelleServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class NoteAnnuelleServiceTest {

    @Mock
    private NoteAnnuelleRepository repository;

    @Mock
    private NoteAnnuelleMapper mapper;

    @Mock
    private ISecurityScopeService scopeService;

    @InjectMocks
    private NoteAnnuelleServiceImpl service;

    private NoteAnnuelleEntity entity;
    private NoteAnnuelleDto dto;
    private NoteAnnuelleCreateUpdateRequest request;

    @BeforeEach
    void setUp() {
        entity = new NoteAnnuelleEntity();
        entity.setId(1L);
        entity.setMatricule("12345");
        entity.setNoteCP(15);

        dto = new NoteAnnuelleDto();
        dto.setId(1L);
        dto.setMatricule("12345");
        dto.setNoteCP(15);

        request = new NoteAnnuelleCreateUpdateRequest();
        request.setMatricule("12345");
        request.setNoteCP(15);
    }

    @Test
    void shouldFindByIdSuccessfully() {
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        doNothing().when(scopeService).requireOwnershipByMatricule("12345");
        when(mapper.toDto(entity)).thenReturn(dto);

        NoteAnnuelleDto result = service.findById(1L);

        assertNotNull(result);
        assertEquals("12345", result.getMatricule());
        verify(repository, times(1)).findById(1L);
    }

    @Test
    void shouldThrowExceptionWhenFindByIdNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> service.findById(99L)
        );

        assertEquals("NoteAnnuelle not found id=99", exception.getMessage());
    }

    @Test
    void shouldCreateSuccessfully() {
        when(mapper.toEntity(request)).thenReturn(entity);
        when(repository.save(any(NoteAnnuelleEntity.class))).thenReturn(entity);
        when(mapper.toDto(entity)).thenReturn(dto);

        NoteAnnuelleDto result = service.create(request);

        assertNotNull(result);
        assertEquals("12345", result.getMatricule());
        verify(repository, times(1)).save(any(NoteAnnuelleEntity.class));
    }

    @Test
    void shouldUpdateSuccessfully() {
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        doNothing().when(scopeService).requireOwnershipByMatricule("12345");
        doNothing().when(mapper).updateEntityFromRequest(request, entity);
        when(repository.save(any(NoteAnnuelleEntity.class))).thenReturn(entity);
        when(mapper.toDto(entity)).thenReturn(dto);

        NoteAnnuelleDto result = service.update(1L, request);

        assertNotNull(result);
        assertEquals("12345", result.getMatricule());
        verify(repository, times(1)).save(any(NoteAnnuelleEntity.class));
    }

    @Test
    void shouldDeleteSuccessfully() {
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        doNothing().when(scopeService).requireOwnershipByMatricule("12345");
        doNothing().when(repository).delete(entity);

        service.delete(1L);

        verify(repository, times(1)).delete(entity);
    }
}
