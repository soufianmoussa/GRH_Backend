package com.example.sirh.service.Anciennetes.impl;

import com.example.sirh.criteria.Anciennetes.AncienneteCriteria;
import com.example.sirh.dto.Anciennetes.AncienneteCreateUpdateRequest;
import com.example.sirh.dto.Anciennetes.AncienneteDto;
import com.example.sirh.entity.Anciennetes.AncienneteEntity;
import com.example.sirh.mapper.Anciennetes.AncienneteMapper;
import com.example.sirh.repository.Anciennetes.AncienneteRepository;
import com.example.sirh.repository.agent.AgentRepository;
import com.example.sirh.entity.agent.Agent;
import com.example.sirh.service.Anciennetes.AncienneteService;
import com.example.sirh.specification.Anciennetes.AncienneteSpecification;
import com.example.sirh.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AncienneteServiceImpl implements AncienneteService {

    private final AncienneteRepository repository;
    private final AncienneteMapper mapper;
    private final AgentRepository agentRepository;

    @Override
    public Page<AncienneteDto> findAll(AncienneteCriteria criteria, Pageable pageable) {
        return repository.findAll(AncienneteSpecification.build(criteria), pageable)
                .map(mapper::toDto);
    }

    @Override
    public AncienneteDto findById(Long id) {
        AncienneteEntity entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Anciennete not found with id=" + id));
        return mapper.toDto(entity);
    }

    @Override
    public AncienneteDto create(AncienneteCreateUpdateRequest request) {
        Agent agent = agentRepository.findById(request.getAgentId())
                .orElseThrow(() -> new ResourceNotFoundException("Agent not found with id=" + request.getAgentId()));
        AncienneteEntity entity = mapper.toEntity(request);
        entity.setAgent(agent);
        return mapper.toDto(repository.save(entity));
    }

    @Override
    public AncienneteDto update(Long id, AncienneteCreateUpdateRequest request) {
        AncienneteEntity entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Anciennete not found with id=" + id));
        Agent agent = agentRepository.findById(request.getAgentId())
                .orElseThrow(() -> new ResourceNotFoundException("Agent not found with id=" + request.getAgentId()));

        mapper.updateEntityFromRequest(request, entity);
        entity.setAgent(agent);
        return mapper.toDto(repository.save(entity));
    }

    @Override
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Anciennete not found with id=" + id);
        }
        repository.deleteById(id);
    }
}
