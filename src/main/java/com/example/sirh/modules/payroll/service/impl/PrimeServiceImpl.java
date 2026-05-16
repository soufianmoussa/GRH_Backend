package com.example.sirh.modules.payroll.service.impl;

import com.example.sirh.modules.payroll.criteria.PrimeCriteria;
import com.example.sirh.modules.payroll.dto.PrimeCreateUpdateRequest;
import com.example.sirh.modules.payroll.dto.PrimeDto;
import com.example.sirh.modules.payroll.entity.PrimeExtraBudgEntity;
import com.example.sirh.shared.exception.ResourceNotFoundException;
import com.example.sirh.modules.payroll.mapper.PrimeMapper;
import com.example.sirh.modules.payroll.repository.PrimeRepository;
import com.example.sirh.modules.agent.repository.AgentRepository;
import com.example.sirh.modules.payroll.service.PrimeService;
import com.example.sirh.modules.payroll.specification.PrimeSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PrimeServiceImpl implements PrimeService {

    private final PrimeRepository repository;
    private final AgentRepository agentRepository;
    private final PrimeMapper mapper;

    @Override
    public Page<PrimeDto> findAll(PrimeCriteria criteria, Pageable pageable) {
        return repository.findAll(PrimeSpecification.build(criteria), pageable)
                .map(mapper::toDto);
    }

    @Override
    public PrimeDto findById(Long id) {
        PrimeExtraBudgEntity entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Prime not found with id=" + id));
        return mapper.toDto(entity);
    }

    @Override
    public PrimeDto create(PrimeCreateUpdateRequest request) {
        PrimeExtraBudgEntity entity = mapper.toEntity(request);
        entity.setAgent(agentRepository.findById(request.getAgentId())
                .orElseThrow(() -> new ResourceNotFoundException("Agent not found with id=" + request.getAgentId())));
        return mapper.toDto(repository.save(entity));
    }

    @Override
    public PrimeDto update(Long id, PrimeCreateUpdateRequest request) {
        PrimeExtraBudgEntity entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Prime not found with id=" + id));
        mapper.updateEntityFromRequest(request, entity);
        entity.setAgent(agentRepository.findById(request.getAgentId())
                .orElseThrow(() -> new ResourceNotFoundException("Agent not found with id=" + request.getAgentId())));
        return mapper.toDto(repository.save(entity));
    }

    @Override
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Prime not found with id=" + id);
        }
        repository.deleteById(id);
    }
}
