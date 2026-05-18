package com.example.sirh.modules.organization.service.impl;

import com.example.sirh.modules.organization.criteria.FonctionCriteria;
import com.example.sirh.modules.organization.dto.FonctionCreateUpdateRequest;
import com.example.sirh.modules.organization.dto.FonctionDto;
import com.example.sirh.modules.organization.entity.FonctionEntity;
import com.example.sirh.modules.organization.mapper.FonctionMapper;
import com.example.sirh.modules.organization.repository.FonctionRepository;
import com.example.sirh.modules.organization.service.FonctionService;
import com.example.sirh.modules.organization.specification.FonctionSpecification;
import com.example.sirh.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class FonctionServiceImpl implements FonctionService {

    private final FonctionRepository repository;
    private final FonctionMapper mapper;

    @Override
    public Page<FonctionDto> findAll(FonctionCriteria criteria, Pageable pageable) {
        return repository.findAll(FonctionSpecification.build(criteria), pageable)
                .map(mapper::toDto);
    }

    @Override
    public FonctionDto findById(Long id) {
        FonctionEntity entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Fonction not found id=" + id));
        return mapper.toDto(entity);
    }

    @Override
    public FonctionDto create(FonctionCreateUpdateRequest request) {
        FonctionEntity entity = mapper.toEntity(request);
        return mapper.toDto(repository.save(entity));
    }

    @Override
    public FonctionDto update(Long id, FonctionCreateUpdateRequest request) {
        FonctionEntity entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Fonction not found id=" + id));
        mapper.updateEntity(request, entity);
        return mapper.toDto(repository.save(entity));
    }

    @Override
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Fonction not found id=" + id);
        }
        repository.deleteById(id);
    }
}

