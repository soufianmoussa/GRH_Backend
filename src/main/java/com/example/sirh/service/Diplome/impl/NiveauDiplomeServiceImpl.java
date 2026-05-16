package com.example.sirh.service.Diplome.impl;

import com.example.sirh.criteria.Diplome.NiveauDiplomeCriteria;
import com.example.sirh.dto.Diplome.NiveauDiplomeCreateUpdateRequest;
import com.example.sirh.dto.Diplome.NiveauDiplomeDto;
import com.example.sirh.entity.Diplome.NiveauDiplomeEntity;
import com.example.sirh.exception.ResourceNotFoundException;
import com.example.sirh.mapper.Diplome.NiveauDiplomeMapper;
import com.example.sirh.repository.Diplome.NiveauDiplomeRepository;
import com.example.sirh.service.Diplome.NiveauDiplomeService;
import com.example.sirh.specification.Diplome.NiveauDiplomeSpecification;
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
