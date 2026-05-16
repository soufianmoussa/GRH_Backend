package com.example.sirh.service.notesAnnuelles.impl;

import com.example.sirh.auth.service.ISecurityScopeService;
import com.example.sirh.criteria.notesAnnuelles.NoteAnnuelleCriteria;
import com.example.sirh.dto.notesAnnuelles.NoteAnnuelleCreateUpdateRequest;
import com.example.sirh.dto.notesAnnuelles.NoteAnnuelleDto;
import com.example.sirh.entity.notesAnnuelles.NoteAnnuelleEntity;
import com.example.sirh.exception.ResourceNotFoundException;
import com.example.sirh.mapper.notesAnnuelles.NoteAnnuelleMapper;
import com.example.sirh.repository.notesAnnuelles.NoteAnnuelleRepository;
import com.example.sirh.service.notesAnnuelles.NoteAnnuelleService;
import com.example.sirh.specification.notesAnnuelles.NoteAnnuelleSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
@RequiredArgsConstructor
public class NoteAnnuelleServiceImpl implements NoteAnnuelleService {

    private final NoteAnnuelleRepository repository;
    private final NoteAnnuelleMapper mapper;
    private final ISecurityScopeService scopeService;

    @Override
    public Page<NoteAnnuelleDto> findAll(NoteAnnuelleCriteria criteria, Pageable pageable) {
        Set<String> allowed = scopeService.allowedMatricules();
        if (allowed == null) {
            return repository.findAll(NoteAnnuelleSpecification.build(criteria), pageable)
                    .map(mapper::toDto);
        }
        return repository.findByMatriculeIn(allowed, pageable)
                .map(mapper::toDto);
    }

    @Override
    public NoteAnnuelleDto findById(Long id) {
        NoteAnnuelleEntity entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("NoteAnnuelle not found id=" + id));
        scopeService.requireOwnershipByMatricule(entity.getMatricule());
        return mapper.toDto(entity);
    }

    @Override
    public NoteAnnuelleDto create(NoteAnnuelleCreateUpdateRequest request) {
        NoteAnnuelleEntity entity = mapper.toEntity(request);
        return mapper.toDto(repository.save(entity));
    }

    @Override
    public NoteAnnuelleDto update(Long id, NoteAnnuelleCreateUpdateRequest request) {
        NoteAnnuelleEntity entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("NoteAnnuelle not found id=" + id));
        scopeService.requireOwnershipByMatricule(entity.getMatricule());
        mapper.updateEntityFromRequest(request, entity);
        return mapper.toDto(repository.save(entity));
    }

    @Override
    public void delete(Long id) {
        NoteAnnuelleEntity entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("NoteAnnuelle not found id=" + id));
        scopeService.requireOwnershipByMatricule(entity.getMatricule());
        repository.delete(entity);
    }
}
