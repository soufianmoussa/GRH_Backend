package com.example.sirh.modules.diplomas.service.impl;

import com.example.sirh.modules.diplomas.criteria.EtablissementCriteria;
import com.example.sirh.modules.diplomas.dto.EtablissementCreateUpdateRequest;
import com.example.sirh.modules.diplomas.dto.EtablissementDto;
import com.example.sirh.modules.diplomas.entity.EtablissementEntity;
import com.example.sirh.shared.exception.ResourceNotFoundException;
import com.example.sirh.modules.diplomas.mapper.EtablissementMapper;
import com.example.sirh.modules.diplomas.repository.EtablissementRepository;
import com.example.sirh.modules.diplomas.service.EtablissementService;
import com.example.sirh.modules.diplomas.specification.EtablissementSpecification;
import com.example.sirh.modules.diplomas.repository.TypeEtablissementRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class EtablissementServiceImpl implements EtablissementService {

    private final EtablissementRepository repository;
    private final EtablissementMapper mapper;
    private final TypeEtablissementRepository typeEtablissementRepository;

    @Override
    public Page<EtablissementDto> findAll(EtablissementCriteria criteria, Pageable pageable) {
        return repository.findAll(EtablissementSpecification.build(criteria), pageable)
                .map(mapper::toDto);
    }

    @Override
    public EtablissementDto findById(Long id) {
        EtablissementEntity entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Etablissement not found id=" + id));
        return mapper.toDto(entity);
    }

    @Override
    @Transactional
    public EtablissementDto create(EtablissementCreateUpdateRequest request) {
        EtablissementEntity entity = mapper.toEntity(request);
        assignAssociations(request, entity);
        return mapper.toDto(repository.save(entity));
    }

    @Override
    @Transactional
    public EtablissementDto update(Long id, EtablissementCreateUpdateRequest request) {
        EtablissementEntity entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Etablissement not found id=" + id));
        mapper.updateEntity(request, entity);
        assignAssociations(request, entity);
        return mapper.toDto(repository.save(entity));
    }

    @Override
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Etablissement not found id=" + id);
        }
        repository.deleteById(id);
    }

    private void assignAssociations(EtablissementCreateUpdateRequest request, EtablissementEntity entity) {
        if (request.getTypeEtabId() != null) {
            entity.setTypeEtab(typeEtablissementRepository.findById(request.getTypeEtabId())
                    .orElseThrow(() -> new ResourceNotFoundException("TypeEtablissement not found with id=" + request.getTypeEtabId())));
        } else {
            entity.setTypeEtab(null);
        }
    }
}
