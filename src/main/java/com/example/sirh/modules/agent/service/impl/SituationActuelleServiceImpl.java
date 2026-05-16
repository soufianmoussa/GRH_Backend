package com.example.sirh.modules.agent.service.impl;

import com.example.sirh.modules.auth.service.ISecurityScopeService;
import com.example.sirh.modules.agent.criteria.SituationActuelleCriteria;
import com.example.sirh.modules.agent.dto.SituationActuelleCreateUpdateRequest;
import com.example.sirh.modules.agent.dto.SituationActuelleDto;
import com.example.sirh.modules.agent.entity.SituationActuelleEntity;
import com.example.sirh.shared.exception.ResourceNotFoundException;
import com.example.sirh.modules.agent.mapper.SituationActuelleMapper;
import com.example.sirh.modules.agent.repository.SituationActuelleRepository;
import com.example.sirh.modules.agent.service.SituationActuelleService;
import com.example.sirh.modules.agent.specification.SituationActuelleSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
@RequiredArgsConstructor
public class SituationActuelleServiceImpl implements SituationActuelleService {

    private final SituationActuelleRepository repository;
    private final SituationActuelleMapper mapper;
    private final ISecurityScopeService scopeService;

    @Override
    public Page<SituationActuelleDto> findAll(SituationActuelleCriteria criteria, Pageable pageable) {
        Set<String> allowed = scopeService.allowedMatricules();
        if (allowed == null) {
            return repository.findAll(SituationActuelleSpecification.build(criteria), pageable)
                    .map(mapper::toDto);
        }
        return repository.findByMatriculeIn(allowed, pageable)
                .map(mapper::toDto);
    }

    @Override
    public SituationActuelleDto findById(Long id) {
        SituationActuelleEntity entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("SituationActuelle not found with id=" + id));
        scopeService.requireOwnershipByMatricule(entity.getMatricule());
        return mapper.toDto(entity);
    }

    @Override
    public SituationActuelleDto create(SituationActuelleCreateUpdateRequest request) {
        SituationActuelleEntity entity = mapper.toEntity(request);
        // Set matricule from authenticated user instead of hardcoded value
        entity.setMatricule(scopeService.currentMatricule());
        return mapper.toDto(repository.save(entity));
    }

    @Override
    public SituationActuelleDto update(Long id, SituationActuelleCreateUpdateRequest request) {
        SituationActuelleEntity entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("SituationActuelle not found with id=" + id));
        scopeService.requireOwnershipByMatricule(entity.getMatricule());
        mapper.updateEntityFromRequest(request, entity);
        return mapper.toDto(repository.save(entity));
    }

    @Override
    public void delete(Long id) {
        SituationActuelleEntity entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("SituationActuelle not found with id=" + id));
        scopeService.requireOwnershipByMatricule(entity.getMatricule());
        repository.delete(entity);
    }
}
