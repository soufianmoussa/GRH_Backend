package com.example.sirh.service.Diplome.impl;

import com.example.sirh.criteria.Diplome.FormationInitialeCriteria;
import com.example.sirh.dto.Diplome.FormationInitialeCreateUpdateRequest;
import com.example.sirh.dto.Diplome.FormationInitialeDto;
import com.example.sirh.entity.Diplome.FormationInitialeEntity;
import com.example.sirh.exception.ResourceNotFoundException;
import com.example.sirh.mapper.Diplome.FormationInitialeMapper;
import com.example.sirh.repository.Diplome.FormationInitialeRepository;
import com.example.sirh.service.Diplome.FormationInitialeService;
import com.example.sirh.specification.Diplome.FormationInitialeSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class FormationInitialeServiceImpl implements FormationInitialeService {

    private final FormationInitialeRepository repository;
    private final FormationInitialeMapper mapper;

    @Override
    public Page<FormationInitialeDto> findAll(FormationInitialeCriteria criteria, Pageable pageable) {
        return repository.findAll(FormationInitialeSpecification.build(criteria), pageable)
                .map(mapper::toDto);
    }

    @Override
    public FormationInitialeDto findById(Long id) {
        FormationInitialeEntity entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("FormationInitiale not found id=" + id));
        return mapper.toDto(entity);
    }

    @Override
    public FormationInitialeDto create(FormationInitialeCreateUpdateRequest request) {
        FormationInitialeEntity entity = mapper.toEntity(request);
        return mapper.toDto(repository.save(entity));
    }

    @Override
    public FormationInitialeDto update(Long id, FormationInitialeCreateUpdateRequest request) {
        FormationInitialeEntity entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("FormationInitiale not found id=" + id));
        mapper.updateEntity(request, entity);
        return mapper.toDto(repository.save(entity));
    }

    @Override
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("FormationInitiale not found id=" + id);
        }
        repository.deleteById(id);
    }
}
