package com.example.sirh.service.referentielDesCompetences.impl;


import com.example.sirh.criteria.referentielDesCompetences.CompetenceCriteria;
import com.example.sirh.dto.referentielDesCompetences.CompetenceCreateUpdateRequest;
import com.example.sirh.dto.referentielDesCompetences.CompetenceDto;
import com.example.sirh.entity.referentielDesCompetences.CompetenceEntity;
import com.example.sirh.entity.referentielDesCompetences.GroupeCompetenceEntity;
import com.example.sirh.exception.ResourceNotFoundException;
import com.example.sirh.mapper.referentielDesCompetences.CompetenceMapper;
import com.example.sirh.repository.referentielDesCompetences.CompetenceRepository;
import com.example.sirh.repository.referentielDesCompetences.GroupeCompetenceRepository;
import com.example.sirh.service.referentielDesCompetences.CompetenceService;
import com.example.sirh.specification.referentielDesCompetences.CompetenceSpecification;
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
