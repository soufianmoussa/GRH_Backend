package com.example.sirh.modules.skills.service.impl;


import com.example.sirh.modules.skills.criteria.CompetenceCriteria;
import com.example.sirh.modules.skills.dto.CompetenceCreateUpdateRequest;
import com.example.sirh.modules.skills.dto.CompetenceDto;
import com.example.sirh.modules.skills.entity.CompetenceEntity;
import com.example.sirh.modules.skills.entity.GroupeCompetenceEntity;
import com.example.sirh.shared.exception.ResourceNotFoundException;
import com.example.sirh.modules.skills.mapper.CompetenceMapper;
import com.example.sirh.modules.skills.repository.CompetenceRepository;
import com.example.sirh.modules.skills.repository.GroupeCompetenceRepository;
import com.example.sirh.modules.skills.service.CompetenceService;
import com.example.sirh.modules.skills.specification.CompetenceSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CompetenceServiceImpl implements CompetenceService {

    private final CompetenceRepository competenceRepository;
    private final GroupeCompetenceRepository groupeRepository;
    private final CompetenceMapper mapper;

    @Override
    public Page<CompetenceDto> findAll(CompetenceCriteria criteria, Pageable pageable) {
        return competenceRepository.findAll(CompetenceSpecification.build(criteria), pageable)
                .map(mapper::toDto);
    }

    @Override
    public CompetenceDto findById(Long id) {
        CompetenceEntity entity = competenceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Competence not found id=" + id));
        return mapper.toDto(entity);
    }

    @Override
    public CompetenceDto create(CompetenceCreateUpdateRequest request) {
        GroupeCompetenceEntity groupe = groupeRepository.findById(request.getGroupeId())
                .orElseThrow(() -> new ResourceNotFoundException("Groupe not found id=" + request.getGroupeId()));

        CompetenceEntity entity = CompetenceEntity.builder()
                .competence(request.getCompetence())
                .description(request.getDescription())
                .groupe(groupe)
                .build();

        return mapper.toDto(competenceRepository.save(entity));
    }

    @Override
    public CompetenceDto update(Long id, CompetenceCreateUpdateRequest request) {
        CompetenceEntity entity = competenceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Competence not found id=" + id));

        GroupeCompetenceEntity groupe = groupeRepository.findById(request.getGroupeId())
                .orElseThrow(() -> new ResourceNotFoundException("Groupe not found id=" + request.getGroupeId()));

        mapper.updateEntity(entity, request.getCompetence(), request.getDescription());
        entity.setGroupe(groupe);

        return mapper.toDto(competenceRepository.save(entity));
    }

    @Override
    public void delete(Long id) {
        if (!competenceRepository.existsById(id)) {
            throw new ResourceNotFoundException("Competence not found id=" + id);
        }
        competenceRepository.deleteById(id);
    }
}
