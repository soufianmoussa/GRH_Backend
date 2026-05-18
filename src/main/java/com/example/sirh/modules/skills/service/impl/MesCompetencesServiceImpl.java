package com.example.sirh.modules.skills.service.impl;

import com.example.sirh.modules.auth.service.ISecurityScopeService;
import com.example.sirh.modules.skills.criteria.MesCompetencesCriteria;
import com.example.sirh.modules.skills.dto.MesCompetencesCreateUpdateRequest;
import com.example.sirh.modules.skills.dto.MesCompetencesDto;
import com.example.sirh.modules.skills.entity.MesCompetencesEntity;
import com.example.sirh.shared.exception.ResourceNotFoundException;
import com.example.sirh.modules.skills.mapper.MesCompetencesMapper;
import com.example.sirh.modules.skills.repository.MesCompetencesRepository;
import com.example.sirh.modules.skills.service.MesCompetencesService;
import com.example.sirh.modules.skills.specification.MesCompetencesSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
@RequiredArgsConstructor
public class MesCompetencesServiceImpl implements MesCompetencesService {

    private final MesCompetencesRepository repository;
    private final MesCompetencesMapper mapper;
    private final ISecurityScopeService scopeService;

    @Override
    public Page<MesCompetencesDto> findAll(MesCompetencesCriteria criteria, Pageable pageable) {
        Set<String> allowed = scopeService.allowedMatricules();
        if (allowed == null) {
            // ADMIN: no filter
            return repository.findAll(MesCompetencesSpecification.build(criteria), pageable)
                    .map(mapper::toDto);
        }
        return repository.findByMatriculeIn(allowed, pageable)
                .map(mapper::toDto);
    }

    @Override
    public MesCompetencesDto findById(Long id) {
        MesCompetencesEntity entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("MesCompetences not found with id=" + id));
        scopeService.requireOwnershipByMatricule(entity.getMatricule());
        return mapper.toDto(entity);
    }

    @Override
    public MesCompetencesDto create(MesCompetencesCreateUpdateRequest request) {
        MesCompetencesEntity entity = mapper.toEntity(request);
        // Set matricule from authenticated user instead of hardcoded value
        entity.setMatricule(scopeService.currentMatricule());
        return mapper.toDto(repository.save(entity));
    }

    @Override
    public MesCompetencesDto update(Long id, MesCompetencesCreateUpdateRequest request) {
        MesCompetencesEntity entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("MesCompetences not found with id=" + id));
        scopeService.requireOwnershipByMatricule(entity.getMatricule());
        mapper.updateEntityFromRequest(request, entity);
        return mapper.toDto(repository.save(entity));
    }

    @Override
    public void delete(Long id) {
        MesCompetencesEntity entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("MesCompetences not found with id=" + id));
        scopeService.requireOwnershipByMatricule(entity.getMatricule());
        repository.delete(entity);
    }
}
