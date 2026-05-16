package com.example.sirh.service.gestionDesMaternite.impl;

import com.example.sirh.criteria.gestionDesMaternite.CongeMaterniteCriteria;
import com.example.sirh.dto.gestionDesMaternite.CongeMaterniteCreateUpdateRequest;
import com.example.sirh.dto.gestionDesMaternite.CongeMaterniteDto;
import com.example.sirh.entity.gestionDesMaternite.CongeMaternite;
import com.example.sirh.entity.agent.Agent;
import com.example.sirh.exception.ResourceNotFoundException;
import com.example.sirh.mapper.gestionDesMaternite.CongeMaterniteMapper;
import com.example.sirh.repository.agent.AgentRepository;
import com.example.sirh.repository.gestionDesMaternite.CongeMaterniteRepository;
import com.example.sirh.service.gestionDesMaternite.CongeMaterniteService;
import com.example.sirh.specification.gestionDesMaternite.CongeMaterniteSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CongeMaterniteServiceImpl implements CongeMaterniteService {

    private final CongeMaterniteRepository repository;
    private final CongeMaterniteMapper mapper;
    private final AgentRepository agentRepository;

    @Override
    public Page<CongeMaterniteDto> findAll(CongeMaterniteCriteria criteria, Pageable pageable) {
        return repository
                .findAll(CongeMaterniteSpecification.build(criteria), pageable)
                .map(mapper::toDto);
    }

    @Override
    public CongeMaterniteDto findById(Long id) {
        CongeMaternite entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("CongeMaternite not found id=" + id));
        return mapper.toDto(entity);
    }

    @Override
    public CongeMaterniteDto create(CongeMaterniteCreateUpdateRequest request) {
        CongeMaternite entity = mapper.toEntity(request);
        Agent agent = agentRepository.findById(request.getAgentId())
                .orElseThrow(() -> new ResourceNotFoundException("Agent not found id=" + request.getAgentId()));
        entity.setAgent(agent);
        return mapper.toDto(repository.save(entity));
    }

    @Override
    public CongeMaterniteDto update(Long id, CongeMaterniteCreateUpdateRequest request) {
        CongeMaternite entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("CongeMaternite not found id=" + id));

        Agent agent = agentRepository.findById(request.getAgentId())
                .orElseThrow(() -> new ResourceNotFoundException("Agent not found id=" + request.getAgentId()));

        mapper.updateEntityFromRequest(request, entity);
        entity.setAgent(agent);
        return mapper.toDto(repository.save(entity));
    }

    @Override
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("CongeMaternite not found id=" + id);
        }
        repository.deleteById(id);
    }
}
