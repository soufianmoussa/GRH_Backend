package com.example.sirh.modules.organization.service.impl;

import com.example.sirh.modules.organization.criteria.ResponsableUniteCriteria;
import com.example.sirh.modules.organization.dto.ResponsableUniteCreateUpdateRequest;
import com.example.sirh.modules.organization.dto.ResponsableUniteDto;
import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.modules.organization.entity.ResponsableUniteEntity;
import com.example.sirh.modules.organization.entity.UniteStructurelleEntity;
import com.example.sirh.shared.exception.BadRequestException;
import com.example.sirh.shared.exception.ResourceNotFoundException;
import com.example.sirh.modules.organization.mapper.ResponsableUniteMapper;
import com.example.sirh.modules.agent.repository.AgentRepository;// Assuming you have this
import com.example.sirh.modules.organization.repository.ResponsableUniteRepository;
import com.example.sirh.modules.organization.repository.UniteStructurelleRepository;
import com.example.sirh.modules.organization.repository.AffectationAgentPosteRepository;
import com.example.sirh.modules.organization.service.ResponsableUniteService;
import com.example.sirh.modules.organization.specification.ResponsableUniteSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ResponsableUniteServiceImpl implements ResponsableUniteService {

    private final ResponsableUniteRepository repository;
    private final ResponsableUniteMapper mapper;
    private final UniteStructurelleRepository uniteRepository;
    private final AgentRepository agentRepository;
    private final AffectationAgentPosteRepository affectationAgentPosteRepository;

    @Override
    public Page<ResponsableUniteDto> findAll(ResponsableUniteCriteria criteria, Pageable pageable) {
        return repository.findAll(ResponsableUniteSpecification.build(criteria), pageable)
                .map(mapper::toDto);
    }

    @Override
    public ResponsableUniteDto findById(Long id) {
        ResponsableUniteEntity entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ResponsableUnite non trouvé avec l'id=" + id));
        return mapper.toDto(entity);
    }

    @Override
    public ResponsableUniteDto create(ResponsableUniteCreateUpdateRequest request) {
        ResponsableUniteEntity entity = mapper.toEntity(request);
        assignRelations(entity, request);
        return mapper.toDto(repository.save(entity));
    }

    @Override
    public ResponsableUniteDto update(Long id, ResponsableUniteCreateUpdateRequest request) {
        ResponsableUniteEntity entity = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ResponsableUnite non trouvé avec l'id=" + id));

        mapper.updateEntityFromRequest(request, entity);
        assignRelations(entity, request);

        return mapper.toDto(repository.save(entity));
    }

    @Override
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("ResponsableUnite non trouvé avec l'id=" + id);
        }
        repository.deleteById(id);
    }

    private void assignRelations(ResponsableUniteEntity entity, ResponsableUniteCreateUpdateRequest request) {
        UniteStructurelleEntity unite = uniteRepository.findById(request.getUniteId())
                .orElseThrow(() -> new BadRequestException("Unité introuvable avec l'id=" + request.getUniteId()));

        Agent agent = agentRepository.findById(request.getAgentId())
                .orElseThrow(() -> new BadRequestException("Agent introuvable avec l'id=" + request.getAgentId()));

        boolean isAffected = affectationAgentPosteRepository.existsActiveAffectationForAgentInUnite(request.getAgentId(), request.getUniteId());
        if (!isAffected) {
            throw new BadRequestException("L'agent sélectionné doit être préalablement affecté à cette unité structurelle.");
        }

        entity.setUnite(unite);
        entity.setAgent(agent);
    }
}