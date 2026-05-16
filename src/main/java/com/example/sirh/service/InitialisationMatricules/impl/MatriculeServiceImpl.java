package com.example.sirh.service.InitialisationMatricules.impl;


import com.example.sirh.criteria.InitialisationMatricules.MatriculeCriteria;
import com.example.sirh.dto.InitialisationMatricules.MatriculeCreateUpdateRequest;
import com.example.sirh.dto.InitialisationMatricules.MatriculeDto;
import com.example.sirh.entity.InitialisationMatricules.MatriculeEntity;
import com.example.sirh.enums.MatriculeStatus;
import com.example.sirh.exception.BadRequestException;
import com.example.sirh.exception.ResourceNotFoundException;
import com.example.sirh.mapper.InitialisationMatricules.MatriculeMapper;
import com.example.sirh.repository.InitialisationMatricules.MatriculeRepository;
import com.example.sirh.service.InitialisationMatricules.MatriculeService;
import com.example.sirh.specification.InitialisationMatricules.MatriculeSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MatriculeServiceImpl implements MatriculeService {

    private final MatriculeRepository repository;
    private final MatriculeMapper mapper;

    @Override
    public Page<MatriculeDto> findAll(MatriculeCriteria criteria, Pageable pageable) {
        return repository.findAll(MatriculeSpecification.build(criteria), pageable)
                .map(mapper::toDto);
    }

    @Override
    public List<MatriculeDto> findAvailable() {
        return repository.findAllByStatusOrderByDateRecrutementDesc(MatriculeStatus.DISPONIBLE)
                .stream()
                .map(mapper::toDto)
                .toList();
    }

    @Override
    public MatriculeDto findById(Long id) {
        MatriculeEntity entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Matricule not found with id=" + id));
        return mapper.toDto(entity);
    }

    @Override
    public MatriculeDto create(MatriculeCreateUpdateRequest request) {
        if (repository.existsByMatricule(request.getMatricule())) {
            throw new BadRequestException("Matricule already exists: " + request.getMatricule());
        }
        MatriculeEntity entity = mapper.toEntity(request);
        return mapper.toDto(repository.save(entity));
    }

    @Override
    public MatriculeDto update(Long id, MatriculeCreateUpdateRequest request) {
        MatriculeEntity entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Matricule not found with id=" + id));

        // if changing matricule, ensure uniqueness
        if (request.getMatricule() != null && !request.getMatricule().equals(entity.getMatricule())) {
            if (repository.existsByMatricule(request.getMatricule())) {
                throw new BadRequestException("Matricule already exists: " + request.getMatricule());
            }
        }

        mapper.updateEntityFromRequest(request, entity);
        return mapper.toDto(repository.save(entity));
    }

    @Override
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Matricule not found with id=" + id);
        }
        repository.deleteById(id);
    }
}
