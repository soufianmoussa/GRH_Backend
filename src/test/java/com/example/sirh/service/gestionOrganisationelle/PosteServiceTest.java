package com.example.sirh.service.gestionOrganisationelle;

import com.example.sirh.criteria.gestionOrganisationelle.PosteCriteria;
import com.example.sirh.dto.gestionOrganisationelle.PosteCreateUpdateRequest;
import com.example.sirh.dto.gestionOrganisationelle.PosteDto;
import com.example.sirh.entity.activitespostes.PosteTravail;
import com.example.sirh.entity.gestionOrganisationelle.FonctionEntity;
import com.example.sirh.entity.gestionOrganisationelle.PosteEntity;
import com.example.sirh.entity.gestionOrganisationelle.UniteStructurelleEntity;
import com.example.sirh.exception.BadRequestException;
import com.example.sirh.exception.ResourceNotFoundException;
import com.example.sirh.mapper.gestionOrganisationelle.PosteMapper;
import com.example.sirh.repository.activitespostes.PosteTravailRepository;
import com.example.sirh.repository.gestionOrganisationelle.FonctionRepository;
import com.example.sirh.repository.gestionOrganisationelle.PosteRepository;
import com.example.sirh.repository.gestionOrganisationelle.UniteStructurelleRepository;
import com.example.sirh.service.gestionOrganisationelle.impl.PosteServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class PosteServiceTest {

    @Mock
    private PosteRepository repository;

    @Mock
    private UniteStructurelleRepository uniteStructurelleRepository;

    @Mock
    private FonctionRepository fonctionRepository;

    @Mock
    private PosteTravailRepository posteTravailRepository;

    @Mock
    private PosteMapper mapper;

    @InjectMocks
    private PosteServiceImpl service;

    private PosteEntity entity;
    private PosteDto dto;
    private PosteCreateUpdateRequest createRequest;
    private PosteCreateUpdateRequest updateRequest;

    @BeforeEach
    void setUp() {
        entity = new PosteEntity();
        entity.setId(1L);
        entity.setCodeCourt("P-01");
        entity.setLibelleDuPoste("Poste 1");

        dto = new PosteDto();
        dto.setId(1L);
        dto.setCodeCourt("P-01");
        dto.setLibelleDuPoste("Poste 1");

        createRequest = new PosteCreateUpdateRequest();
        createRequest.setCodeCourt("P-01");
        createRequest.setLibelleDuPoste("Poste 1");

        updateRequest = new PosteCreateUpdateRequest();
        updateRequest.setCodeCourt("P-02");
        updateRequest.setLibelleDuPoste("Poste 2");
    }

    @Test
    @SuppressWarnings("unchecked")
    void shouldFindAll() {
        Page<PosteEntity> page = new PageImpl<>(Collections.singletonList(entity));
        when(repository.findAll(any(Specification.class), any(Pageable.class))).thenReturn(page);
        when(mapper.toDto(entity)).thenReturn(dto);

        Page<PosteDto> result = service.findAll(new PosteCriteria(), Pageable.unpaged());

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals("P-01", result.getContent().get(0).getCodeCourt());
    }

    @Test
    void shouldFindAllNoPagination() {
        when(repository.findAll()).thenReturn(Collections.singletonList(entity));
        when(mapper.toDto(entity)).thenReturn(dto);

        List<PosteDto> result = service.findAllNoPagination();

        assertFalse(result.isEmpty());
        assertEquals(1, result.size());
    }

    @Test
    void shouldFindById() {
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(mapper.toDto(entity)).thenReturn(dto);

        PosteDto result = service.findById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getId());
    }

    @Test
    void shouldThrowWhenFindByIdNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.findById(99L));
    }

    @Test
    void shouldCreatePoste() {
        when(repository.existsByCodeCourt(createRequest.getCodeCourt())).thenReturn(false);
        when(mapper.toEntity(createRequest)).thenReturn(entity);
        when(repository.save(any(PosteEntity.class))).thenReturn(entity);
        when(mapper.toDto(entity)).thenReturn(dto);

        PosteDto result = service.create(createRequest);

        assertNotNull(result);
        verify(repository).save(any(PosteEntity.class));
    }

    @Test
    void shouldCreatePosteWithRelations() {
        createRequest.setUniteStructurelleId(10L);
        createRequest.setFonctionId(20L);
        createRequest.setPosteTravailId(30L);

        UniteStructurelleEntity unite = new UniteStructurelleEntity();
        unite.setId(10L);
        FonctionEntity fonction = new FonctionEntity();
        fonction.setId(20L);
        PosteTravail pt = new PosteTravail();
        pt.setId(30L);

        when(repository.existsByCodeCourt(createRequest.getCodeCourt())).thenReturn(false);
        when(mapper.toEntity(createRequest)).thenReturn(entity);
        when(uniteStructurelleRepository.findById(10L)).thenReturn(Optional.of(unite));
        when(fonctionRepository.findById(20L)).thenReturn(Optional.of(fonction));
        when(posteTravailRepository.findById(30L)).thenReturn(Optional.of(pt));
        
        when(repository.save(any(PosteEntity.class))).thenReturn(entity);
        when(mapper.toDto(entity)).thenReturn(dto);

        PosteDto result = service.create(createRequest);

        assertNotNull(result);
        assertEquals(unite, entity.getUniteStructurelle());
        assertEquals(fonction, entity.getFonction());
        assertEquals(pt, entity.getPosteTravail());
    }

    @Test
    void shouldThrowBadRequestWhenCreateCodeExists() {
        when(repository.existsByCodeCourt(createRequest.getCodeCourt())).thenReturn(true);

        assertThrows(BadRequestException.class, () -> service.create(createRequest));
    }

    @Test
    void shouldUpdatePoste() {
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(repository.existsByCodeCourtAndIdNot(updateRequest.getCodeCourt(), 1L)).thenReturn(false);
        doNothing().when(mapper).updateEntity(updateRequest, entity);
        when(repository.save(entity)).thenReturn(entity);
        when(mapper.toDto(entity)).thenReturn(dto);

        PosteDto result = service.update(1L, updateRequest);

        assertNotNull(result);
        verify(repository).save(entity);
    }

    @Test
    void shouldThrowBadRequestWhenUpdateCodeExistsForAnotherPoste() {
        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(repository.existsByCodeCourtAndIdNot(updateRequest.getCodeCourt(), 1L)).thenReturn(true);

        assertThrows(BadRequestException.class, () -> service.update(1L, updateRequest));
    }

    @Test
    void shouldDeletePoste() {
        when(repository.existsById(1L)).thenReturn(true);
        doNothing().when(repository).deleteById(1L);

        service.delete(1L);

        verify(repository).deleteById(1L);
    }

    @Test
    void shouldThrowWhenDeleteNotFound() {
        when(repository.existsById(99L)).thenReturn(false);

        assertThrows(ResourceNotFoundException.class, () -> service.delete(99L));
    }
}
