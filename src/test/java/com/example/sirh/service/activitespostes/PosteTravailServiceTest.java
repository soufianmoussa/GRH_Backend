package com.example.sirh.modules.organization.service;

import com.example.sirh.modules.organization.dto.PosteTravailDTO;
import com.example.sirh.modules.reference.entity.EmploiEntity;
import com.example.sirh.modules.reference.entity.FamilleEmploiEntity;
import com.example.sirh.modules.organization.entity.PosteTravail;
import com.example.sirh.modules.reference.entity.FamilleProfessionnelleEntity;
import com.example.sirh.shared.exception.ResourceNotFoundException;
import com.example.sirh.modules.organization.mapper.PosteTravailMapper;
import com.example.sirh.modules.reference.repository.EmploiRepository;
import com.example.sirh.modules.reference.repository.FamilleEmploiRepository;
import com.example.sirh.modules.organization.repository.ActiviteRepository;
import com.example.sirh.modules.organization.repository.PosteTravailRepository;
import com.example.sirh.modules.reference.repository.FamilleProfessionnelleRepository;
import com.example.sirh.modules.organization.service.impl.PosteTravailServiceImpl;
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
public class PosteTravailServiceTest {

    @Mock
    private PosteTravailRepository repository;

    @Mock
    private ActiviteRepository activiteRepository;

    @Mock
    private FamilleProfessionnelleRepository fpRepository;

    @Mock
    private FamilleEmploiRepository feRepository;

    @Mock
    private EmploiRepository emploiRepository;

    @Mock
    private PosteTravailMapper mapper;

    @InjectMocks
    private PosteTravailServiceImpl service;

    private PosteTravail entity;
    private PosteTravailDTO dto;

    @BeforeEach
    void setUp() {
        entity = new PosteTravail();
        entity.setId(1L);
        entity.setDesignationObjet("Admin");

        dto = new PosteTravailDTO();
        dto.setId(1L);
        dto.setDesignationObjet("Admin");
    }

    @Test
    void shouldFindByIdSuccessfully() {
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(mapper.toDto(entity)).thenReturn(dto);

        PosteTravailDTO result = service.findById(1L);

        assertNotNull(result);
        assertEquals("Admin", result.getDesignationObjet());
        verify(repository, times(1)).findById(1L);
    }

    @Test
    void shouldThrowExceptionWhenFindByIdNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(
                ResourceNotFoundException.class,
                () -> service.findById(99L)
        );

        assertEquals("Poste de travail introuvable, id=99", exception.getMessage());
    }

    @Test
    void shouldCreateSuccessfully() {
        when(mapper.toEntity(dto)).thenReturn(entity);
        when(repository.save(any(PosteTravail.class))).thenReturn(entity);
        when(mapper.toDto(entity)).thenReturn(dto);

        PosteTravailDTO result = service.create(dto);

        assertNotNull(result);
        assertEquals("Admin", result.getDesignationObjet());
        verify(repository, times(1)).save(any(PosteTravail.class));
    }

    @Test
    void shouldUpdateSuccessfully() {
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(repository.save(any(PosteTravail.class))).thenReturn(entity);
        when(mapper.toDto(entity)).thenReturn(dto);

        PosteTravailDTO result = service.update(1L, dto);

        assertNotNull(result);
        assertEquals("Admin", result.getDesignationObjet());
        verify(repository, times(1)).save(any(PosteTravail.class));
    }

    @Test
    void shouldDeleteSuccessfully() {
        when(repository.existsById(1L)).thenReturn(true);
        when(activiteRepository.existsByPosteTravailId(1L)).thenReturn(false);
        doNothing().when(repository).deleteById(1L);

        service.delete(1L);

        verify(repository, times(1)).deleteById(1L);
    }
}
