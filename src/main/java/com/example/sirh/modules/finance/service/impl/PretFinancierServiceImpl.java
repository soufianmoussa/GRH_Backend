package com.example.sirh.modules.finance.service.impl;

import com.example.sirh.modules.finance.criteria.PretFinancierCriteria;
import com.example.sirh.modules.finance.dto.PretFinancierCreateUpdateRequest;
import com.example.sirh.modules.finance.dto.PretFinancierDto;
import com.example.sirh.modules.finance.entity.PretFinancierEntity;
import com.example.sirh.shared.exception.ResourceNotFoundException;
import com.example.sirh.modules.finance.mapper.PretFinancierMapper;
import com.example.sirh.modules.finance.repository.PretFinancierRepository;
import com.example.sirh.modules.agent.repository.AgentRepository;
import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.modules.finance.service.PretFinancierService;
import com.example.sirh.modules.finance.specification.PretFinancierSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PretFinancierServiceImpl implements PretFinancierService {

    private final PretFinancierRepository repository;
    private final PretFinancierMapper mapper;
    private final AgentRepository agentRepository;

    @Override
    public Page<PretFinancierDto> findAll(PretFinancierCriteria criteria, Pageable pageable) {
        return repository.findAll(PretFinancierSpecification.build(criteria), pageable)
                .map(mapper::toDto);
    }

    @Override
    public PretFinancierDto findById(Long id) {
        PretFinancierEntity entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pret not found with id=" + id));
        return mapper.toDto(entity);
    }

    @Override
    public PretFinancierDto create(PretFinancierCreateUpdateRequest request) {
        Agent agent = agentRepository.findById(request.getAgentId())
                .orElseThrow(() -> new ResourceNotFoundException("Agent not found with id=" + request.getAgentId()));
        PretFinancierEntity entity = mapper.toEntity(request);
        entity.setAgent(agent);
        return mapper.toDto(repository.save(entity));
    }

    @Override
    public PretFinancierDto update(Long id, PretFinancierCreateUpdateRequest request) {
        PretFinancierEntity entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Pret not found with id=" + id));
        Agent agent = agentRepository.findById(request.getAgentId())
                .orElseThrow(() -> new ResourceNotFoundException("Agent not found with id=" + request.getAgentId()));

        mapper.updateEntityFromRequest(request, entity);
        entity.setAgent(agent);
        return mapper.toDto(repository.save(entity));
    }

    @Override
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Pret not found with id=" + id);
        }
        repository.deleteById(id);
    }
}
