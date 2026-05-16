package com.example.sirh.service.Diplome.impl;

import com.example.sirh.criteria.Diplome.EtablissementCriteria;
import com.example.sirh.dto.Diplome.EtablissementCreateUpdateRequest;
import com.example.sirh.dto.Diplome.EtablissementDto;
import com.example.sirh.entity.Diplome.EtablissementEntity;
import com.example.sirh.exception.ResourceNotFoundException;
import com.example.sirh.mapper.Diplome.EtablissementMapper;
import com.example.sirh.repository.Diplome.EtablissementRepository;
import com.example.sirh.service.Diplome.EtablissementService;
import com.example.sirh.specification.Diplome.EtablissementSpecification;
import com.example.sirh.repository.Diplome.TypeEtablissementRepository;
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
