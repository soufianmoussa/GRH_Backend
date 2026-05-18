package com.example.sirh.modules.agent.service.impl;


import com.example.sirh.modules.agent.criteria.ServiceAnterieurCriteria;
import com.example.sirh.modules.agent.dto.ServiceAnterieurCreateUpdateRequest;
import com.example.sirh.modules.agent.dto.ServiceAnterieurDto;
import com.example.sirh.modules.agent.entity.ServiceAnterieurEntity;
import com.example.sirh.shared.exception.ResourceNotFoundException;
import com.example.sirh.modules.agent.repository.ServiceAnterieurRepository;
import com.example.sirh.modules.agent.repository.AgentRepository;
import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.modules.agent.service.ServiceAnterieurService;
import com.example.sirh.modules.agent.mapper.ServiceAnterieurMapper;
import com.example.sirh.modules.agent.specification.ServiceAnterieurSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ServiceAnterieurServiceImpl implements ServiceAnterieurService {

    private final ServiceAnterieurRepository repository;
    private final ServiceAnterieurMapper mapper;
    private final AgentRepository agentRepository;

    @Override
    public Page<ServiceAnterieurDto> findAll(ServiceAnterieurCriteria criteria, Pageable pageable) {
        return repository.findAll(ServiceAnterieurSpecification.build(criteria), pageable)
                .map(mapper::toDto);
    }

    @Override
    public ServiceAnterieurDto findById(Long id) {
        ServiceAnterieurEntity entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Service antérieur not found with id=" + id));
        return mapper.toDto(entity);
    }

    @Override
    public ServiceAnterieurDto create(ServiceAnterieurCreateUpdateRequest request) {
        Agent agent = agentRepository.findById(request.getAgentId())
                .orElseThrow(() -> new ResourceNotFoundException("Agent not found with id=" + request.getAgentId()));
        ServiceAnterieurEntity entity = mapper.toEntity(request);
        entity.setAgent(agent);
        return mapper.toDto(repository.save(entity));
    }

    @Override
    public ServiceAnterieurDto update(Long id, ServiceAnterieurCreateUpdateRequest request) {
        ServiceAnterieurEntity entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Service antérieur not found with id=" + id));
        Agent agent = agentRepository.findById(request.getAgentId())
                .orElseThrow(() -> new ResourceNotFoundException("Agent not found with id=" + request.getAgentId()));

        mapper.updateEntityFromRequest(request, entity);
        entity.setAgent(agent);
        return mapper.toDto(repository.save(entity));
    }

    @Override
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Service antérieur not found with id=" + id);
        }
        repository.deleteById(id);
    }
}
