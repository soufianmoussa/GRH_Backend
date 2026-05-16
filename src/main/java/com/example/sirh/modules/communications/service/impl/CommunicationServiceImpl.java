package com.example.sirh.modules.communications.service.impl;

import com.example.sirh.modules.communications.criteria.CommunicationCriteria;
import com.example.sirh.modules.communications.dto.CommunicationCreateUpdateRequest;
import com.example.sirh.modules.communications.dto.CommunicationDto;
import com.example.sirh.modules.communications.entity.CommunicationEntity;
import com.example.sirh.modules.communications.mapper.CommunicationMapper;
import com.example.sirh.modules.communications.repository.CommunicationRepository;
import com.example.sirh.modules.agent.repository.AgentRepository;
import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.modules.communications.service.CommunicationService;
import com.example.sirh.modules.communications.specification.CommunicationSpecification;
import com.example.sirh.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CommunicationServiceImpl implements CommunicationService {

    private final CommunicationRepository repository;
    private final CommunicationMapper mapper;
    private final AgentRepository agentRepository;

    @Override
    public Page<CommunicationDto> findAll(CommunicationCriteria criteria, Pageable pageable) {
        return repository.findAll(CommunicationSpecification.build(criteria), pageable)
                .map(mapper::toDto);
    }

    @Override
    public CommunicationDto findById(Long id) {
        CommunicationEntity entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Communication not found with id=" + id));
        return mapper.toDto(entity);
    }

    @Override
    public CommunicationDto create(CommunicationCreateUpdateRequest request) {
        Agent agent = agentRepository.findById(request.getAgentId())
                .orElseThrow(() -> new ResourceNotFoundException("Agent not found with id=" + request.getAgentId()));
        CommunicationEntity entity = mapper.toEntity(request);
        entity.setAgent(agent);
        return mapper.toDto(repository.save(entity));
    }

    @Override
    public CommunicationDto update(Long id, CommunicationCreateUpdateRequest request) {
        CommunicationEntity entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Communication not found with id=" + id));
        Agent agent = agentRepository.findById(request.getAgentId())
                .orElseThrow(() -> new ResourceNotFoundException("Agent not found with id=" + request.getAgentId()));

        mapper.updateEntityFromRequest(request, entity);
        entity.setAgent(agent);
        return mapper.toDto(repository.save(entity));
    }

    @Override
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Communication not found with id=" + id);
        }
        repository.deleteById(id);
    }
}
