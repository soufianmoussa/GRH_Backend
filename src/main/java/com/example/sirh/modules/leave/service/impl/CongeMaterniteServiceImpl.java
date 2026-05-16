package com.example.sirh.modules.leave.service.impl;

import com.example.sirh.modules.leave.criteria.CongeMaterniteCriteria;
import com.example.sirh.modules.leave.dto.CongeMaterniteCreateUpdateRequest;
import com.example.sirh.modules.leave.dto.CongeMaterniteDto;
import com.example.sirh.modules.leave.entity.CongeMaternite;
import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.shared.exception.ResourceNotFoundException;
import com.example.sirh.modules.leave.mapper.CongeMaterniteMapper;
import com.example.sirh.modules.agent.repository.AgentRepository;
import com.example.sirh.modules.leave.repository.CongeMaterniteRepository;
import com.example.sirh.modules.leave.service.CongeMaterniteService;
import com.example.sirh.modules.leave.specification.CongeMaterniteSpecification;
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
