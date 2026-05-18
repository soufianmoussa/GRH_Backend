package com.example.sirh.modules.diplomas.service.impl;

import com.example.sirh.modules.diplomas.criteria.TypeEtablissementCriteria;
import com.example.sirh.modules.diplomas.dto.TypeEtablissementCreateUpdateRequest;
import com.example.sirh.modules.diplomas.dto.TypeEtablissementDto;
import com.example.sirh.modules.diplomas.entity.TypeEtablissementEntity;
import com.example.sirh.shared.exception.ResourceNotFoundException;
import com.example.sirh.modules.diplomas.mapper.TypeEtablissementMapper;
import com.example.sirh.modules.diplomas.repository.TypeEtablissementRepository;
import com.example.sirh.modules.diplomas.service.TypeEtablissementService;
import com.example.sirh.modules.diplomas.specification.TypeEtablissementSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TypeEtablissementServiceImpl implements TypeEtablissementService {

    private final TypeEtablissementRepository repository;
    private final TypeEtablissementMapper mapper;

    @Override
    public Page<TypeEtablissementDto> findAll(TypeEtablissementCriteria criteria, Pageable pageable) {
        return repository.findAll(TypeEtablissementSpecification.build(criteria), pageable)
                .map(mapper::toDto);
    }

    @Override
    public TypeEtablissementDto findById(Long id) {
        TypeEtablissementEntity entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Type Etablissement not found id=" + id));
        return mapper.toDto(entity);
    }

    @Override
    public TypeEtablissementDto create(TypeEtablissementCreateUpdateRequest request) {
        TypeEtablissementEntity entity = mapper.toEntity(request);
        return mapper.toDto(repository.save(entity));
    }

    @Override
    public TypeEtablissementDto update(Long id, TypeEtablissementCreateUpdateRequest request) {
        TypeEtablissementEntity entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Type Etablissement not found id=" + id));
        mapper.updateEntity(request, entity);
        return mapper.toDto(repository.save(entity));
    }

    @Override
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Type Etablissement not found id=" + id);
        }
        repository.deleteById(id);
    }
}
