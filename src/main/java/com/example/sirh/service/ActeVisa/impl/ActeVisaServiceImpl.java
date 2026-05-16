package com.example.sirh.service.ActeVisa.impl;

import com.example.sirh.criteria.ActeVisa.ActeVisaCriteria;
import com.example.sirh.dto.ActeVisa.ActeVisaCreateUpdateRequest;
import com.example.sirh.dto.ActeVisa.ActeVisaDto;
import com.example.sirh.entity.ActeVisa.ActeVisaEntity;
import com.example.sirh.mapper.ActeVisa.ActeVisaMapper;
import com.example.sirh.repository.ActeVisa.ActeVisaRepository;
import com.example.sirh.service.ActeVisa.ActeVisaService;
import com.example.sirh.specification.ActeVisa.ActeVisaSpecification;
import com.example.sirh.exception.ResourceNotFoundException;
import com.example.sirh.repository.agent.AgentRepository;
import com.example.sirh.entity.agent.Agent;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ActeVisaServiceImpl implements ActeVisaService {

    private final ActeVisaRepository repository;
    private final ActeVisaMapper mapper;
    private final AgentRepository agentRepository;

    @Override
    public Page<ActeVisaDto> findAll(ActeVisaCriteria criteria, Pageable pageable) {
        return repository.findAll(ActeVisaSpecification.build(criteria), pageable)
                .map(mapper::toDto);
    }

    @Override
    public ActeVisaDto findById(Long id) {
        ActeVisaEntity entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ActeVisa not found with id=" + id));
        return mapper.toDto(entity);
    }

    @Override
    public ActeVisaDto create(ActeVisaCreateUpdateRequest request) {
        Agent agent = agentRepository.findById(request.getAgentId())
                .orElseThrow(() -> new ResourceNotFoundException("Agent not found with id=" + request.getAgentId()));
        ActeVisaEntity entity = mapper.toEntity(request);
        entity.setAgent(agent);
        return mapper.toDto(repository.save(entity));
    }

    @Override
    public ActeVisaDto update(Long id, ActeVisaCreateUpdateRequest request) {
        ActeVisaEntity entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ActeVisa not found with id=" + id));
        Agent agent = agentRepository.findById(request.getAgentId())
                .orElseThrow(() -> new ResourceNotFoundException("Agent not found with id=" + request.getAgentId()));

        mapper.updateEntityFromRequest(request, entity);
        entity.setAgent(agent);
        return mapper.toDto(repository.save(entity));
    }

    @Override
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("ActeVisa not found with id=" + id);
        }
        repository.deleteById(id);
    }
}
