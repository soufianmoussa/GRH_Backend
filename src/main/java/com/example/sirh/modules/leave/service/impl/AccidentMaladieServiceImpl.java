package com.example.sirh.modules.leave.service.impl;

import com.example.sirh.modules.leave.criteria.AccidentMaladieCriteria;
import com.example.sirh.modules.leave.dto.AccidentMaladieCreateUpdateRequest;
import com.example.sirh.modules.leave.dto.AccidentMaladieDto;
import com.example.sirh.modules.leave.entity.AccidentMaladie;
import com.example.sirh.shared.exception.ResourceNotFoundException;
import com.example.sirh.modules.leave.mapper.AccidentMaladieMapper;
import com.example.sirh.modules.leave.repository.AccidentMaladieRepository;
import com.example.sirh.modules.leave.service.AccidentMaladieService;
import com.example.sirh.modules.agent.repository.AgentRepository;
import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.modules.leave.specification.AccidentMaladieSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AccidentMaladieServiceImpl implements AccidentMaladieService {

    private final AccidentMaladieRepository repository;
    private final AccidentMaladieMapper mapper;
    private final AgentRepository agentRepository;

    @Override
    public Page<AccidentMaladieDto> findAll(AccidentMaladieCriteria criteria, Pageable pageable) {
        return repository
                .findAll(AccidentMaladieSpecification.build(criteria), pageable)
                .map(mapper::toDto);
    }

    @Override
    public AccidentMaladieDto findById(Long id) {
        AccidentMaladie entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("AccidentMaladie not found id=" + id));
        return mapper.toDto(entity);
    }

    @Override
    public AccidentMaladieDto create(AccidentMaladieCreateUpdateRequest request) {
        Agent agent = agentRepository.findById(request.getAgentId())
                .orElseThrow(() -> new ResourceNotFoundException("Agent not found with id=" + request.getAgentId()));
        AccidentMaladie entity = mapper.toEntity(request);
        entity.setAgent(agent);
        return mapper.toDto(repository.save(entity));
    }

    @Override
    public AccidentMaladieDto update(Long id, AccidentMaladieCreateUpdateRequest request) {
        AccidentMaladie entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("AccidentMaladie not found id=" + id));
        Agent agent = agentRepository.findById(request.getAgentId())
                .orElseThrow(() -> new ResourceNotFoundException("Agent not found with id=" + request.getAgentId()));

        mapper.updateEntityFromRequest(request, entity);
        entity.setAgent(agent);
        return mapper.toDto(repository.save(entity));
    }

    @Override
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("AccidentMaladie not found id=" + id);
        }
        repository.deleteById(id);
    }
}
