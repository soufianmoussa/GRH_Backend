package com.example.sirh.modules.skills.service.impl;

import com.example.sirh.modules.skills.dto.CompetenceNotationCreateUpdateRequest;
import com.example.sirh.modules.skills.dto.CompetenceNotationDto;
import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.modules.skills.entity.CompetenceEntity;
import com.example.sirh.modules.skills.entity.CompetenceNotationEntity;
import com.example.sirh.shared.exception.ResourceNotFoundException;
import com.example.sirh.modules.skills.mapper.CompetenceNotationMapper;
import com.example.sirh.modules.agent.repository.AgentRepository;
import com.example.sirh.modules.skills.repository.CompetenceNotationRepository;
import com.example.sirh.modules.skills.repository.CompetenceRepository;
import com.example.sirh.modules.skills.service.CompetenceNotationService;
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
