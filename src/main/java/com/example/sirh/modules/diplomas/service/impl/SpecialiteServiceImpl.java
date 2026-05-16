package com.example.sirh.modules.diplomas.service.impl;

import com.example.sirh.modules.diplomas.criteria.SpecialiteCriteria;
import com.example.sirh.modules.diplomas.dto.SpecialiteCreateUpdateRequest;
import com.example.sirh.modules.diplomas.dto.SpecialiteDto;
import com.example.sirh.modules.diplomas.entity.SpecialiteEntity;
import com.example.sirh.shared.exception.ResourceNotFoundException;
import com.example.sirh.modules.diplomas.mapper.SpecialiteMapper;
import com.example.sirh.modules.diplomas.repository.SpecialiteRepository;
import com.example.sirh.modules.diplomas.service.SpecialiteService;
import com.example.sirh.modules.diplomas.specification.SpecialiteSpecification;
import com.example.sirh.modules.diplomas.repository.FormationInitialeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class SpecialiteServiceImpl implements SpecialiteService {

    private final SpecialiteRepository repository;
    private final SpecialiteMapper mapper;
    private final FormationInitialeRepository formationInitialeRepository;

    @Override
    public Page<SpecialiteDto> findAll(SpecialiteCriteria criteria, Pageable pageable) {
        return repository.findAll(SpecialiteSpecification.build(criteria), pageable)
                .map(mapper::toDto);
    }

    @Override
    public SpecialiteDto findById(Long id) {
        SpecialiteEntity entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Specialite not found id=" + id));
        return mapper.toDto(entity);
    }

    @Override
    @Transactional
    public SpecialiteDto create(SpecialiteCreateUpdateRequest request) {
        SpecialiteEntity entity = mapper.toEntity(request);
        assignAssociations(request, entity);
        return mapper.toDto(repository.save(entity));
    }

    @Override
    @Transactional
    public SpecialiteDto update(Long id, SpecialiteCreateUpdateRequest request) {
        SpecialiteEntity entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Specialite not found id=" + id));
        mapper.updateEntity(request, entity);
        assignAssociations(request, entity);
        return mapper.toDto(repository.save(entity));
    }

    @Override
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Specialite not found id=" + id);
        }
        repository.deleteById(id);
    }

    private void assignAssociations(SpecialiteCreateUpdateRequest request, SpecialiteEntity entity) {
        if (request.getFormationInitialeId() != null) {
            entity.setFormationInitiale(formationInitialeRepository.findById(request.getFormationInitialeId())
                    .orElseThrow(() -> new ResourceNotFoundException("FormationInitiale not found with id=" + request.getFormationInitialeId())));
        } else {
            entity.setFormationInitiale(null);
        }
    }
}
