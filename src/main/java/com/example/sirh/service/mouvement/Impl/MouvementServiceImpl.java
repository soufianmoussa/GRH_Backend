package com.example.sirh.service.mouvement.Impl;


import com.example.sirh.auth.service.ISecurityScopeService;
import com.example.sirh.criteria.mouvement.MouvementCriteria;
import com.example.sirh.dto.mouvement.MouvementDto;
import com.example.sirh.entity.agent.Agent;
import com.example.sirh.entity.mouvement.Mouvement;
import com.example.sirh.exception.InvalidMouvementDateException;
import com.example.sirh.exception.ResourceNotFoundException;
import com.example.sirh.mapper.mouvement.MouvementMapper;
import com.example.sirh.repository.agent.AgentRepository;
import com.example.sirh.repository.mouvement.MouvementRepository;
import com.example.sirh.service.mouvement.MouvementService;
import com.example.sirh.specification.mouvement.MouvementSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class MouvementServiceImpl implements MouvementService {

    private final MouvementRepository repository;
    private final MouvementMapper mapper;
    private final AgentRepository agentRepository;
    private final ISecurityScopeService securityScope;

    @Override
    @Transactional(readOnly = true)
    public List<MouvementDto> search(MouvementCriteria criteria) {
        if (!securityScope.isAdmin()) {
            criteria.setAgentIds(securityScope.allowedAgentIds());
        }
        List<Mouvement> result =
                repository.findAll(MouvementSpecification.byCriteria(criteria));
        return mapper.toDtoList(result);
    }

    @Override
    @Transactional(readOnly = true)
    public List<MouvementDto> searchMyMouvements(MouvementCriteria criteria) {
        Long agentId = securityScope.currentAgentId();
        criteria.setAgentId(agentId);
        List<Mouvement> result =
                repository.findAll(MouvementSpecification.byCriteria(criteria));
        return mapper.toDtoList(result);
    }

    @Override
    @Transactional(readOnly = true)
    public MouvementDto getById(Long id) {
        Mouvement mouvement = repository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Mouvement not found with id " + id)
                );
        securityScope.requireOwnershipByAgentId(mouvement.getAgent().getId());
        return mapper.toDto(mouvement);
    }

    private void validateDates(MouvementDto dto) {
        if (dto.getDateEffet() != null && dto.getDateFinPrevisionnelle() != null) {
            if (dto.getDateEffet().isAfter(dto.getDateFinPrevisionnelle())) {
                throw new InvalidMouvementDateException("La date d'effet doit être avant ou égale à la date de fin prévisionnelle.");
            }
        }
    }

    // ➕ CREATE
    @Override
    public MouvementDto save(MouvementDto dto) {
        validateDates(dto);
        Mouvement entity = mapper.toEntity(dto);
        entity.setId(null);
        entity.setAnnule(false);

        if (dto.getAgentId() != null) {
            Agent agent = agentRepository.findById(dto.getAgentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Agent not found with id " + dto.getAgentId()));
            entity.setAgent(agent);
        }

        return mapper.toDto(repository.save(entity));
    }

    @Override
    public MouvementDto update(Long id, MouvementDto dto) {
        validateDates(dto);
        Mouvement existing = repository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Mouvement not found with id " + id)
                );

        existing.setDateEffet(dto.getDateEffet());
        existing.setActe(dto.getActe());
        existing.setTypeActe(dto.getTypeActe());
        existing.setDateFinPrevisionnelle(dto.getDateFinPrevisionnelle());

        if (dto.getAgentId() != null) {
            Agent agent = agentRepository.findById(dto.getAgentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Agent not found with id " + dto.getAgentId()));
            existing.setAgent(agent);
        }

        return mapper.toDto(repository.save(existing));
    }

    @Override
    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Mouvement not found with id " + id);
        }
        repository.deleteById(id);
    }
}