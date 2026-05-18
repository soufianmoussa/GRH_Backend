package com.example.sirh.modules.agent.service.impl;

import com.example.sirh.modules.auth.service.ISecurityScopeService;
import com.example.sirh.modules.agent.dto.AdresseDto;
import com.example.sirh.modules.agent.dto.CoordonneesProfessionnellesDto;
import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.modules.agent.entity.Adresse;
import com.example.sirh.modules.agent.entity.CoordonneesProfessionnelles;
import com.example.sirh.modules.agent.enums.TypeAdresse;
import com.example.sirh.shared.exception.BadRequestException;
import com.example.sirh.shared.exception.ResourceNotFoundException;
import com.example.sirh.modules.agent.mapper.AgentSubEntitiesMapper;
import com.example.sirh.modules.agent.repository.AdresseRepository;
import com.example.sirh.modules.agent.repository.AgentRepository;
import com.example.sirh.modules.agent.repository.CoordonneesProfessionnellesRepository;
import com.example.sirh.modules.agent.service.AgentSelfEditService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
public class AgentSelfEditServiceImpl implements AgentSelfEditService {

    private final AgentRepository agentRepository;
    private final AdresseRepository adresseRepository;
    private final CoordonneesProfessionnellesRepository coordonneesProfessionnellesRepository;
    private final AgentSubEntitiesMapper subMapper;
    private final ISecurityScopeService scopeService;

    @Override
    @Transactional
    public List<AdresseDto> updateMyAdresses(List<AdresseDto> dtos) {
        Long agentId = scopeService.currentAgentId();
        Agent agent = agentRepository.findById(agentId)
                .orElseThrow(() -> new ResourceNotFoundException("Agent introuvable"));

        List<AdresseDto> incoming = dtos != null ? dtos : List.of();

        long principales = incoming.stream()
                .filter(d -> d.getType() == TypeAdresse.PRINCIPALE)
                .count();
        if (principales > 1) {
            throw new BadRequestException("Une seule adresse PRINCIPALE est autorisee par agent");
        }

        List<Adresse> existing = adresseRepository.findAllByAgent_IdOrderByTypeAscIdAsc(agentId);
        Map<Long, Adresse> byId = new HashMap<>();
        for (Adresse a : existing) byId.put(a.getId(), a);

        Set<Long> keptIds = new HashSet<>();
        for (AdresseDto dto : incoming) {
            Adresse entity = dto.getId() != null ? byId.get(dto.getId()) : null;
            if (entity == null) entity = new Adresse();
            subMapper.update(dto, entity);
            entity.setAgent(agent);
            Adresse saved = adresseRepository.save(entity);
            keptIds.add(saved.getId());
        }

        for (Adresse old : existing) {
            if (!keptIds.contains(old.getId())) {
                adresseRepository.delete(old);
            }
        }

        return subMapper.toAdresseDtos(adresseRepository.findAllByAgent_IdOrderByTypeAscIdAsc(agentId));
    }

    @Override
    @Transactional
    public CoordonneesProfessionnellesDto updateMyCoordonneesPro(CoordonneesProfessionnellesDto dto) {
        Long agentId = scopeService.currentAgentId();
        Agent agent = agentRepository.findById(agentId)
                .orElseThrow(() -> new ResourceNotFoundException("Agent introuvable"));

        CoordonneesProfessionnelles cp = coordonneesProfessionnellesRepository.findByAgent_Id(agentId)
                .orElseGet(CoordonneesProfessionnelles::new);
        subMapper.update(dto, cp);
        cp.setAgent(agent);
        coordonneesProfessionnellesRepository.save(cp);

        return subMapper.toDto(cp);
    }
}
