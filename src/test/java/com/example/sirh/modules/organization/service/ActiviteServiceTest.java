package com.example.sirh.modules.organization.service;

import com.example.sirh.modules.organization.dto.ActiviteCreateUpdateRequest;
import com.example.sirh.modules.organization.dto.ActiviteDTO;
import com.example.sirh.modules.organization.entity.Activite;
import com.example.sirh.modules.organization.entity.PosteTravail;
import com.example.sirh.shared.exception.ResourceNotFoundException;
import com.example.sirh.modules.organization.mapper.ActiviteMapper;
import com.example.sirh.modules.organization.repository.ActiviteRepository;
import com.example.sirh.modules.organization.repository.PosteTravailRepository;
import com.example.sirh.modules.organization.service.impl.ActiviteServiceImpl;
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
public class ActiviteServiceTest {

    @Mock
    private ActiviteRepository repository;

    @Mock
    private PosteTravailRepository posteTravailRepository;

    @Mock
    private ActiviteMapper mapper;

    @InjectMocks
    private ActiviteServiceImpl service;

    private Activite entity;
    private ActiviteDTO dto;
    private ActiviteCreateUpdateRequest request;
    private PosteTravail pt;

    @BeforeEach
    void setUp() {
        pt = new PosteTravail();
        pt.setId(10L);

        entity = new Activite();
        entity.setId(1L);
        entity.setDesignationObjet("Coder");
        entity.setPosteTravail(pt);

        dto = new ActiviteDTO();
        dto.setId(1L);
        dto.setDesignationObjet("Coder");

        request = new ActiviteCreateUpdateRequest();
        request.setDesignationObjet("Coder");
        request.setPosteTravailId(10L);
    }

    @Test
    void shouldFindByIdSuccessfully() {
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(mapper.toDto(entity)).thenReturn(dto);

        ActiviteDTO result = service.findById(1L);

        assertNotNull(result);
        assertEquals("Coder", result.getDesignationObjet());
        verify(repository, times(1)).findById(1L);
    }

    @Test
    void shouldThrowExceptionWhenFindByIdNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> service.findById(99L)
        );

        assertEquals("Activité introuvable, id=99", exception.getMessage());
    }

    @Test
    void shouldCreateSuccessfully() {
        when(posteTravailRepository.findById(10L)).thenReturn(Optional.of(pt));
        when(repository.existsByDesignationObjetIgnoreCaseAndPosteTravailId("Coder", 10L)).thenReturn(false);
        when(mapper.toEntity(request)).thenReturn(entity);
        when(repository.save(any(Activite.class))).thenReturn(entity);
        when(mapper.toDto(entity)).thenReturn(dto);

        ActiviteDTO result = service.create(request);

        assertNotNull(result);
        assertEquals("Coder", result.getDesignationObjet());
        verify(repository, times(1)).save(any(Activite.class));
    }

    @Test
    void shouldUpdateSuccessfully() {
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(posteTravailRepository.findById(10L)).thenReturn(Optional.of(pt));
        when(repository.existsByDesignationObjetIgnoreCaseAndPosteTravailIdAndIdNot("Coder", 10L, 1L)).thenReturn(false);
        doNothing().when(mapper).updateEntity(request, entity);
        when(repository.save(any(Activite.class))).thenReturn(entity);
        when(mapper.toDto(entity)).thenReturn(dto);

        ActiviteDTO result = service.update(1L, request);

        assertNotNull(result);
        assertEquals("Coder", result.getDesignationObjet());
        verify(repository, times(1)).save(any(Activite.class));
    }

    @Test
    void shouldDeleteSuccessfully() {
        when(repository.existsById(1L)).thenReturn(true);
        doNothing().when(repository).deleteById(1L);

        service.delete(1L);

        verify(repository, times(1)).deleteById(1L);
    }
}
