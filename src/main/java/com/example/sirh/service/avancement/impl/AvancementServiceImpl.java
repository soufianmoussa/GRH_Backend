package com.example.sirh.service.avancement.impl;

import com.example.sirh.criteria.avancement.AvancementCriteria;
import com.example.sirh.dto.avancement.AvancementCreateUpdateRequest;
import com.example.sirh.dto.avancement.AvancementDto;
import com.example.sirh.entity.avancement.AvancementEntity;
import com.example.sirh.mapper.avancement.AvancementMapper;
import com.example.sirh.repository.avancement.AvancementRepository;
import com.example.sirh.repository.agent.AgentRepository;
import com.example.sirh.entity.agent.Agent;
import com.example.sirh.auth.service.ISecurityScopeService;
import com.example.sirh.service.avancement.AvancementService;
import com.example.sirh.specification.avancement.AvancementSpecification;
import com.example.sirh.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AvancementServiceImpl implements AvancementService {

    private final AvancementRepository repository;
    private final AvancementMapper mapper;
    private final AgentRepository agentRepository;
    private final ISecurityScopeService scopeService;

    @Override
    public Page<AvancementDto> findAll(AvancementCriteria criteria, Pageable pageable) {
        return repository.findAll(AvancementSpecification.build(criteria), pageable)
                .map(mapper::toDto);
    }

    @Override
    public Page<AvancementDto> findMine(Pageable pageable) {
        Long agentId = scopeService.currentAgentId();
        return repository.findByAgentId(agentId, pageable)
                .map(mapper::toDto);
    }

    @Override
    public AvancementDto findById(Long id) {
        AvancementEntity entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Avancement not found with id=" + id));
        return mapper.toDto(entity);
    }

    @Override
    public AvancementDto create(AvancementCreateUpdateRequest request) {
        Agent agent = agentRepository.findById(request.getAgentId())
                .orElseThrow(() -> new ResourceNotFoundException("Agent not found with id=" + request.getAgentId()));
        AvancementEntity entity = mapper.toEntity(request);
        entity.setAgent(agent);
        return mapper.toDto(repository.save(entity));
    }

    @Override
    public AvancementDto update(Long id, AvancementCreateUpdateRequest request) {
        AvancementEntity entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Avancement not found with id=" + id));
        Agent agent = agentRepository.findById(request.getAgentId())
                .orElseThrow(() -> new ResourceNotFoundException("Agent not found with id=" + request.getAgentId()));

        mapper.updateEntityFromRequest(request, entity);
        entity.setAgent(agent);
        return mapper.toDto(repository.save(entity));
    }

    @Override
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Avancement not found with id=" + id);
        }
        repository.deleteById(id);
    }
}

