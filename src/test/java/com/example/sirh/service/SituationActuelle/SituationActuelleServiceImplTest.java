package com.example.sirh.service.SituationActuelle;
import com.example.sirh.service.SituationActuelle.impl.*;

import com.example.sirh.auth.service.ISecurityScopeService;
import com.example.sirh.criteria.SituationActuelle.SituationActuelleCriteria;
import com.example.sirh.dto.SituationActuelle.SituationActuelleCreateUpdateRequest;
import com.example.sirh.dto.SituationActuelle.SituationActuelleDto;
import com.example.sirh.entity.SituationActuelle.SituationActuelleEntity;
import com.example.sirh.exception.ResourceNotFoundException;
import com.example.sirh.mapper.SituationActuelle.SituationActuelleMapper;
import com.example.sirh.repository.SituationActuelle.SituationActuelleRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SituationActuelleServiceImplTest {

    @Mock
    private SituationActuelleRepository repository;
    @Mock
    private SituationActuelleMapper mapper;
    @Mock
    private ISecurityScopeService scopeService;

    @InjectMocks
    private SituationActuelleServiceImpl situationActuelleService;

    @Test
    void findAll_WithAllowedMatricules() {
        SituationActuelleCriteria criteria = new SituationActuelleCriteria();
        Pageable pageable = PageRequest.of(0, 10);
        SituationActuelleEntity entity = new SituationActuelleEntity();
        SituationActuelleDto dto = new SituationActuelleDto();
        Set<String> allowed = Set.of("M123");

        when(scopeService.allowedMatricules()).thenReturn(allowed);
        when(repository.findByMatriculeIn(allowed, pageable)).thenReturn(new PageImpl<>(List.of(entity)));
        when(mapper.toDto(entity)).thenReturn(dto);

        Page<SituationActuelleDto> result = situationActuelleService.findAll(criteria, pageable);

        assertNotNull(result);
        assertEquals(1, result.getContent().size());
        verify(repository).findByMatriculeIn(allowed, pageable);
    }

    @Test
    void findById_Success() {
        SituationActuelleEntity entity = new SituationActuelleEntity();
        entity.setId(1L);
        entity.setMatricule("M123");
        SituationActuelleDto dto = new SituationActuelleDto();

        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(mapper.toDto(entity)).thenReturn(dto);

        SituationActuelleDto result = situationActuelleService.findById(1L);

        assertNotNull(result);
        verify(scopeService).requireOwnershipByMatricule("M123");
    }

    @Test
    void create_Success() {
        SituationActuelleCreateUpdateRequest request = new SituationActuelleCreateUpdateRequest();
        SituationActuelleEntity entity = new SituationActuelleEntity();
        SituationActuelleDto dto = new SituationActuelleDto();

        when(mapper.toEntity(request)).thenReturn(entity);
        when(scopeService.currentMatricule()).thenReturn("M123");
        when(repository.save(entity)).thenReturn(entity);
        when(mapper.toDto(entity)).thenReturn(dto);

        SituationActuelleDto result = situationActuelleService.create(request);

        assertNotNull(result);
        assertEquals("M123", entity.getMatricule());
        verify(repository).save(entity);
    }

    @Test
    void update_Success() {
        SituationActuelleCreateUpdateRequest request = new SituationActuelleCreateUpdateRequest();
        SituationActuelleEntity entity = new SituationActuelleEntity();
        entity.setId(1L);
        entity.setMatricule("M123");
        SituationActuelleDto dto = new SituationActuelleDto();

        when(repository.findById(1L)).thenReturn(Optional.of(entity));
        when(repository.save(entity)).thenReturn(entity);
        when(mapper.toDto(entity)).thenReturn(dto);

        SituationActuelleDto result = situationActuelleService.update(1L, request);

        assertNotNull(result);
        verify(scopeService).requireOwnershipByMatricule("M123");
        verify(mapper).updateEntityFromRequest(request, entity);
        verify(repository).save(entity);
    }

    @Test
    void delete_Success() {
        SituationActuelleEntity entity = new SituationActuelleEntity();
        entity.setId(1L);
        entity.setMatricule("M123");

        when(repository.findById(1L)).thenReturn(Optional.of(entity));

        situationActuelleService.delete(1L);

        verify(scopeService).requireOwnershipByMatricule("M123");
        verify(repository).delete(entity);
    }
}
