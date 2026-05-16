package com.example.sirh.service.gestionDesMaternite.impl;

import com.example.sirh.criteria.gestionDesMaternite.AccidentMaladieCriteria;
import com.example.sirh.dto.gestionDesMaternite.AccidentMaladieCreateUpdateRequest;
import com.example.sirh.dto.gestionDesMaternite.AccidentMaladieDto;
import com.example.sirh.entity.gestionDesMaternite.AccidentMaladie;
import com.example.sirh.exception.ResourceNotFoundException;
import com.example.sirh.mapper.gestionDesMaternite.AccidentMaladieMapper;
import com.example.sirh.repository.gestionDesMaternite.AccidentMaladieRepository;
import com.example.sirh.service.gestionDesMaternite.AccidentMaladieService;
import com.example.sirh.repository.agent.AgentRepository;
import com.example.sirh.entity.agent.Agent;
import com.example.sirh.specification.gestionDesMaternite.AccidentMaladieSpecification;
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
