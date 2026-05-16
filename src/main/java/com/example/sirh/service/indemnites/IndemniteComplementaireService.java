package com.example.sirh.service.indemnites;


import com.example.sirh.entity.agent.Agent;
import com.example.sirh.repository.agent.AgentRepository;
import com.example.sirh.client.UserServiceClient;
import com.example.sirh.criteria.indemnites.SearchCriteria;
import com.example.sirh.dto.indemnites.IndemniteComplementaireDto;
import com.example.sirh.dto.indemnites.IndemniteComplementaireWithUserDto;
import com.example.sirh.dto.indemnites.UserDto;
import com.example.sirh.entity.indemnites.IndemniteComplementaire;
import com.example.sirh.exception.BadRequestException;
import com.example.sirh.exception.ResourceNotFoundException;
import com.example.sirh.mapper.indemnites.IndemniteComplementaireMapper;
import com.example.sirh.repository.indemnites.IndemniteComplementaireRepository;
import com.example.sirh.specification.indemnites.IndemniteComplementaireSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class IndemniteComplementaireService {

    private final IndemniteComplementaireRepository repository;
    private final IndemniteComplementaireMapper mapper;
    private final UserServiceClient userServiceClient;
    private final AgentRepository agentRepository;

    // CRUD
    public List<IndemniteComplementaireDto> getAll() {
        return repository.findAll().stream().map(mapper::toDto).toList();
    }

    public IndemniteComplementaireDto getById(Long id) {
        return repository.findById(id).map(mapper::toDto)
                .orElseThrow(() -> new ResourceNotFoundException("Not found id=" + id));
    }

    public IndemniteComplementaireDto create(IndemniteComplementaireDto dto) {
        if (dto.agentId() == null) {
            throw new BadRequestException("Agent ID is required");
        }
        Agent agent = agentRepository.findById(dto.agentId())
                .orElseThrow(() -> new BadRequestException("Agent does not exist: " + dto.agentId()));

        IndemniteComplementaire entity = mapper.toEntity(dto);
        entity.setAgent(agent);
        return mapper.toDto(repository.save(entity));
    }


    public IndemniteComplementaireDto update(Long id, IndemniteComplementaireDto dto) {
        IndemniteComplementaire existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Not found id=" + id));
        Agent agent = agentRepository.findById(dto.agentId())
                .orElseThrow(() -> new BadRequestException("Agent does not exist: " + dto.agentId()));
                
        existing.setAgent(agent);
        existing.setRubrique(dto.rubrique());
        existing.setMontantRubrique(dto.montantRubrique());
        existing.setNombre(dto.nombre());
        existing.setUniteTempsMesure(dto.uniteTempsMesure());
        existing.setDateOrigine(dto.dateOrigine());
        return mapper.toDto(repository.save(existing));
    }

    public void delete(Long id) {
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Not found id=" + id);
        }
        repository.deleteById(id);
    }

    // Search + optional user enrichment
    public Page<?> search(SearchCriteria criteria, Pageable pageable) {
        Specification<IndemniteComplementaire> spec = Specification.allOf(
                IndemniteComplementaireSpecification.hasAgentId(criteria.agentId()),
                IndemniteComplementaireSpecification.hasRubrique(criteria.rubrique()),
                IndemniteComplementaireSpecification.inDateRange(criteria.searchStartDate(), criteria.searchEndDate())
        );

        Page<IndemniteComplementaire> page = repository.findAll(spec, pageable);

        if (!criteria.includeUser()) return page.map(mapper::toDto);

        Set<String> matricules = page.stream().map(ic -> ic.getAgent().getMatricule())
                .filter(Objects::nonNull).collect(Collectors.toSet());
        Map<String, UserDto> users = userServiceClient.getUsersBulk(matricules);

        return page.map(ic -> new IndemniteComplementaireWithUserDto(
                ic.getId(),
                ic.getAgent().getId(),
                ic.getAgent().getMatricule(),
                ic.getAgent().getNom(),
                ic.getAgent().getPrenom(),
                ic.getRubrique(),
                ic.getMontantRubrique(),
                ic.getNombre(),
                ic.getUniteTempsMesure(),
                ic.getDateOrigine(),
                users.get(ic.getAgent().getMatricule())
        ));
    }
}
