package com.example.sirh.modules.diplomas.service.impl;

import com.example.sirh.modules.diplomas.criteria.FormationInitialeCriteria;
import com.example.sirh.modules.diplomas.dto.FormationInitialeCreateUpdateRequest;
import com.example.sirh.modules.diplomas.dto.FormationInitialeDto;
import com.example.sirh.modules.diplomas.entity.FormationInitialeEntity;
import com.example.sirh.shared.exception.ResourceNotFoundException;
import com.example.sirh.modules.diplomas.mapper.FormationInitialeMapper;
import com.example.sirh.modules.diplomas.repository.FormationInitialeRepository;
import com.example.sirh.modules.diplomas.service.FormationInitialeService;
import com.example.sirh.modules.diplomas.specification.FormationInitialeSpecification;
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
