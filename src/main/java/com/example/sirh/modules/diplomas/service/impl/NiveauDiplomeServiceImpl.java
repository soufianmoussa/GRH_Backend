package com.example.sirh.modules.diplomas.service.impl;

import com.example.sirh.modules.diplomas.criteria.NiveauDiplomeCriteria;
import com.example.sirh.modules.diplomas.dto.NiveauDiplomeCreateUpdateRequest;
import com.example.sirh.modules.diplomas.dto.NiveauDiplomeDto;
import com.example.sirh.modules.diplomas.entity.NiveauDiplomeEntity;
import com.example.sirh.shared.exception.ResourceNotFoundException;
import com.example.sirh.modules.diplomas.mapper.NiveauDiplomeMapper;
import com.example.sirh.modules.diplomas.repository.NiveauDiplomeRepository;
import com.example.sirh.modules.diplomas.service.NiveauDiplomeService;
import com.example.sirh.modules.diplomas.specification.NiveauDiplomeSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class NiveauDiplomeServiceImpl implements NiveauDiplomeService {

    private final NiveauDiplomeRepository repository;
    private final NiveauDiplomeMapper mapper;

    @Override
    public Page<NiveauDiplomeDto> findAll(NiveauDiplomeCriteria criteria, Pageable pageable) {
        return repository.findAll(NiveauDiplomeSpecification.build(criteria), pageable)
                .map(mapper::toDto);
    }

    @Override
    public NiveauDiplomeDto findById(Long id) {
        NiveauDiplomeEntity entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Niveau Diplome not found id=" + id));
        return mapper.toDto(entity);
    }

    @Override
    public NiveauDiplomeDto create(NiveauDiplomeCreateUpdateRequest request) {
        NiveauDiplomeEntity entity = mapper.toEntity(request);
        return mapper.toDto(repository.save(entity));
    }

    @Override
    public NiveauDiplomeDto update(Long id, NiveauDiplomeCreateUpdateRequest request) {
        NiveauDiplomeEntity entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Niveau Diplome not found id=" + id));
        mapper.updateEntity(request, entity);
        return mapper.toDto(repository.save(entity));
    }

    @Override
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Niveau Diplome not found id=" + id);
        }
        repository.deleteById(id);
    }
}
