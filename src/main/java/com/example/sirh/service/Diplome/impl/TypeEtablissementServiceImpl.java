package com.example.sirh.service.Diplome.impl;

import com.example.sirh.criteria.Diplome.TypeEtablissementCriteria;
import com.example.sirh.dto.Diplome.TypeEtablissementCreateUpdateRequest;
import com.example.sirh.dto.Diplome.TypeEtablissementDto;
import com.example.sirh.entity.Diplome.TypeEtablissementEntity;
import com.example.sirh.exception.ResourceNotFoundException;
import com.example.sirh.mapper.Diplome.TypeEtablissementMapper;
import com.example.sirh.repository.Diplome.TypeEtablissementRepository;
import com.example.sirh.service.Diplome.TypeEtablissementService;
import com.example.sirh.specification.Diplome.TypeEtablissementSpecification;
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
