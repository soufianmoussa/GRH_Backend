package com.example.sirh.service.ServiceAnterieur.impl;


import com.example.sirh.criteria.ServiceAnterieur.ServiceAnterieurCriteria;
import com.example.sirh.dto.ServiceAnterieur.ServiceAnterieurCreateUpdateRequest;
import com.example.sirh.dto.ServiceAnterieur.ServiceAnterieurDto;
import com.example.sirh.entity.ServiceAnterieur.ServiceAnterieurEntity;
import com.example.sirh.exception.ResourceNotFoundException;
import com.example.sirh.repository.ServiceAnterieur.ServiceAnterieurRepository;
import com.example.sirh.repository.agent.AgentRepository;
import com.example.sirh.entity.agent.Agent;
import com.example.sirh.service.ServiceAnterieur.ServiceAnterieurService;
import com.example.sirh.mapper.ServiceAnterieur.ServiceAnterieurMapper;
import com.example.sirh.specification.ServiceAnterieur.ServiceAnterieurSpecification;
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
