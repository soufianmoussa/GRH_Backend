package com.example.sirh.service.distinctionsHonorifiques.impl;

import com.example.sirh.criteria.distinctionsHonorifiques.DistinctionHonorifiqueCriteria;
import com.example.sirh.dto.distinctionsHonorifiques.DistinctionHonorifiqueDto;
import com.example.sirh.entity.distinctionsHonorifiques.DistinctionHonorifique;
import com.example.sirh.mapper.distinctionsHonorifiques.DistinctionHonorifiqueMapper;
import com.example.sirh.repository.distinctionsHonorifiques.DistinctionHonorifiqueRepository;
import com.example.sirh.service.distinctionsHonorifiques.DistinctionHonorifiqueService;
import com.example.sirh.specification.distinctionsHonorifiques.DistinctionHonorifiqueSpecification;
import com.example.sirh.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DistinctionHonorifiqueServiceImpl implements DistinctionHonorifiqueService {

    private final DistinctionHonorifiqueRepository repository;
    private final DistinctionHonorifiqueMapper mapper;

    @Override
    public List<DistinctionHonorifiqueDto> findAll(DistinctionHonorifiqueCriteria criteria) {

        return repository
                .findAll(DistinctionHonorifiqueSpecification.build(criteria))
                .stream()
                .map(mapper::toDto)
                .toList();
    }

    @Override
    public DistinctionHonorifiqueDto findById(Long id) {
        return repository.findById(id)
                .map(mapper::toDto)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Distinction not found"));
    }

    @Override
    public DistinctionHonorifiqueDto save(DistinctionHonorifiqueDto dto) {
        DistinctionHonorifique entity = mapper.toEntity(dto);
        return mapper.toDto(repository.save(entity));
    }

    @Override
    public DistinctionHonorifiqueDto update(Long id, DistinctionHonorifiqueDto dto) {

        DistinctionHonorifique entity = repository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Distinction not found"));

        entity.setMatricule(dto.getMatricule());
        entity.setDateEffet(dto.getDateEffet());
        entity.setDistinction(dto.getDistinction());

        return mapper.toDto(repository.save(entity));
    }

    @Override
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Distinction not found");
        }
        repository.deleteById(id);
    }
}