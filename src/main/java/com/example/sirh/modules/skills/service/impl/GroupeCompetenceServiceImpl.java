package com.example.sirh.modules.skills.service.impl;


import com.example.sirh.modules.skills.criteria.GroupeCompetenceCriteria;
import com.example.sirh.modules.skills.dto.GroupeCompetenceCreateUpdateRequest;
import com.example.sirh.modules.skills.dto.GroupeCompetenceDto;
import com.example.sirh.modules.skills.entity.GroupeCompetenceEntity;
import com.example.sirh.shared.exception.ConflictException;
import com.example.sirh.shared.exception.ResourceNotFoundException;
import com.example.sirh.modules.skills.mapper.GroupeCompetenceMapper;
import com.example.sirh.modules.skills.repository.GroupeCompetenceRepository;
import com.example.sirh.modules.skills.service.GroupeCompetenceService;
import com.example.sirh.modules.skills.specification.GroupeCompetenceSpecification;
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