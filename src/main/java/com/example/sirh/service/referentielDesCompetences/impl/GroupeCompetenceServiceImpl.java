package com.example.sirh.service.referentielDesCompetences.impl;


import com.example.sirh.criteria.referentielDesCompetences.GroupeCompetenceCriteria;
import com.example.sirh.dto.referentielDesCompetences.GroupeCompetenceCreateUpdateRequest;
import com.example.sirh.dto.referentielDesCompetences.GroupeCompetenceDto;
import com.example.sirh.entity.referentielDesCompetences.GroupeCompetenceEntity;
import com.example.sirh.exception.ConflictException;
import com.example.sirh.exception.ResourceNotFoundException;
import com.example.sirh.mapper.referentielDesCompetences.GroupeCompetenceMapper;
import com.example.sirh.repository.referentielDesCompetences.GroupeCompetenceRepository;
import com.example.sirh.service.referentielDesCompetences.GroupeCompetenceService;
import com.example.sirh.specification.referentielDesCompetences.GroupeCompetenceSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class GroupeCompetenceServiceImpl implements GroupeCompetenceService {

    private final GroupeCompetenceRepository repository;
    private final GroupeCompetenceMapper mapper;

    @Override
    public Page<GroupeCompetenceDto> findAll(GroupeCompetenceCriteria criteria, Pageable pageable) {
        return repository.findAll(GroupeCompetenceSpecification.build(criteria), pageable)
                .map(mapper::toDto);
    }

    @Override
    public GroupeCompetenceDto findById(Long id) {
        GroupeCompetenceEntity entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("GroupeCompetence not found id=" + id));
        return mapper.toDto(entity);
    }

    @Override
    public GroupeCompetenceDto create(GroupeCompetenceCreateUpdateRequest request) {
        if (repository.existsByNameIgnoreCase(request.getName())) {
            throw new ConflictException("Groupe déjà existant : " + request.getName());
        }
        GroupeCompetenceEntity entity = mapper.toEntity(request);
        return mapper.toDto(repository.save(entity));
    }

    @Override
    public GroupeCompetenceDto update(Long id, GroupeCompetenceCreateUpdateRequest request) {
        GroupeCompetenceEntity entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("GroupeCompetence not found id=" + id));

        // optionnel: empêcher duplication si name change
        if (request.getName() != null
                && !request.getName().equalsIgnoreCase(entity.getName())
                && repository.existsByNameIgnoreCase(request.getName())) {
            throw new ConflictException("Groupe déjà existant : " + request.getName());
        }

        mapper.updateEntityFromRequest(request, entity);
        return mapper.toDto(repository.save(entity));
    }

    @Override
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("GroupeCompetence not found id=" + id);
        }
        repository.deleteById(id);
    }
}