package com.example.sirh.service.referentielDesCompetences.impl;

import com.example.sirh.dto.referentielDesCompetences.CompetenceNotationCreateUpdateRequest;
import com.example.sirh.dto.referentielDesCompetences.CompetenceNotationDto;
import com.example.sirh.entity.agent.Agent;
import com.example.sirh.entity.referentielDesCompetences.CompetenceEntity;
import com.example.sirh.entity.referentielDesCompetences.CompetenceNotationEntity;
import com.example.sirh.exception.ResourceNotFoundException;
import com.example.sirh.mapper.referentielDesCompetences.CompetenceNotationMapper;
import com.example.sirh.repository.agent.AgentRepository;
import com.example.sirh.repository.referentielDesCompetences.CompetenceNotationRepository;
import com.example.sirh.repository.referentielDesCompetences.CompetenceRepository;
import com.example.sirh.service.referentielDesCompetences.CompetenceNotationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CompetenceNotationServiceImpl implements CompetenceNotationService {

    private final CompetenceNotationRepository repository;
    private final AgentRepository agentRepository;
    private final CompetenceRepository competenceRepository;
    private final CompetenceNotationMapper mapper;

    @Override
    @Transactional
    public CompetenceNotationDto saveNotation(CompetenceNotationCreateUpdateRequest request) {
        Agent agent = agentRepository.findById(request.getAgentId())
                .orElseThrow(() -> new ResourceNotFoundException("Agent not found with id: " + request.getAgentId()));

        CompetenceEntity competence = competenceRepository.findById(request.getCompetenceId())
                .orElseThrow(() -> new ResourceNotFoundException("Competence not found with id: " + request.getCompetenceId()));

        CompetenceNotationEntity entity = repository.findByAgentIdAndCompetenceId(request.getAgentId(), request.getCompetenceId())
                .orElse(CompetenceNotationEntity.builder()
                        .agent(agent)
                        .competence(competence)
                        .build());

        entity.setNotation(request.getNotation());

        return mapper.toDto(repository.save(entity));
    }

    @Override
    @Transactional(readOnly = true)
    public List<CompetenceNotationDto> getNotationsByAgent(Long agentId) {
        if (!agentRepository.existsById(agentId)) {
            throw new ResourceNotFoundException("Agent not found with id: " + agentId);
        }
        return repository.findAllByAgentId(agentId).stream()
                .map(mapper::toDto)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void deleteNotation(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Notation not found with id: " + id);
        }
        repository.deleteById(id);
    }
}
