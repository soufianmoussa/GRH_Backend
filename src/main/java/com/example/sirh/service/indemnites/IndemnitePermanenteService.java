package com.example.sirh.service.indemnites;



import com.example.sirh.entity.agent.Agent;
import com.example.sirh.repository.agent.AgentRepository;
import com.example.sirh.client.UserServiceClient;
import com.example.sirh.criteria.indemnites.SearchCriteria;
import com.example.sirh.dto.indemnites.IndemnitePermanenteDto;
import com.example.sirh.dto.indemnites.IndemnitePermanenteWithUserDto;
import com.example.sirh.dto.indemnites.UserDto;
import com.example.sirh.entity.indemnites.IndemnitePermanente;
import com.example.sirh.exception.BadRequestException;
import com.example.sirh.exception.ResourceNotFoundException;
import com.example.sirh.mapper.indemnites.IndemnitePermanenteMapper;
import com.example.sirh.repository.indemnites.IndemnitePermanenteRepository;
import com.example.sirh.specification.indemnites.IndemnitePermanenteSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class IndemnitePermanenteService {

    private final IndemnitePermanenteRepository repository;
    private final IndemnitePermanenteMapper mapper;
    private final UserServiceClient userServiceClient;
    private final AgentRepository agentRepository;

    // CRUD
    public List<IndemnitePermanenteDto> getAll() {
        return repository.findAll().stream().map(mapper::toDto).toList();
    }

    public IndemnitePermanenteDto getById(Long id) {
        return repository.findById(id).map(mapper::toDto)
                .orElseThrow(() -> new ResourceNotFoundException("Not found id=" + id));
    }

    public IndemnitePermanenteDto create(IndemnitePermanenteDto dto) {
        if (dto.agentId() == null) {
            throw new BadRequestException("Agent ID is required");
        }
        Agent agent = agentRepository.findById(dto.agentId())
                .orElseThrow(() -> new BadRequestException("Agent does not exist: " + dto.agentId()));

        IndemnitePermanente entity = mapper.toEntity(dto);
        entity.setAgent(agent);
        return mapper.toDto(repository.save(entity));
    }

    public IndemnitePermanenteDto update(Long id, IndemnitePermanenteDto dto) {
        IndemnitePermanente existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Not found id=" + id));
        Agent agent = agentRepository.findById(dto.agentId())
                .orElseThrow(() -> new BadRequestException("Agent does not exist: " + dto.agentId()));
                
        existing.setAgent(agent);
        existing.setDateDebutAttribution(dto.dateDebutAttribution());
        existing.setDateFinAttribution(dto.dateFinAttribution());
        existing.setRubrique(dto.rubrique());
        existing.setMontantRubrique(dto.montantRubrique());
        existing.setNombreTaux(dto.nombreTaux());
        existing.setUniteTempsMesure(dto.uniteTempsMesure());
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
        Specification<IndemnitePermanente> spec = Specification.allOf(
                IndemnitePermanenteSpecification.hasAgentId(criteria.agentId()),
                IndemnitePermanenteSpecification.hasRubrique(criteria.rubrique()),
                IndemnitePermanenteSpecification.overlapsPeriod(criteria.searchStartDate(), criteria.searchEndDate())
        );

        Page<IndemnitePermanente> page = repository.findAll(spec, pageable);

        if (!criteria.includeUser()) return page.map(mapper::toDto);

        Set<String> matricules = page.stream().map(ip -> ip.getAgent().getMatricule())
                .filter(Objects::nonNull).collect(Collectors.toSet());
        Map<String, UserDto> users = userServiceClient.getUsersBulk(matricules);

        return page.map(ip -> new IndemnitePermanenteWithUserDto(
                ip.getId(),
                ip.getAgent().getId(),
                ip.getAgent().getMatricule(),
                ip.getAgent().getNom(),
                ip.getAgent().getPrenom(),
                ip.getDateDebutAttribution(),
                ip.getDateFinAttribution(),
                ip.getRubrique(),
                ip.getMontantRubrique(),
                ip.getNombreTaux(),
                ip.getUniteTempsMesure(),
                users.get(ip.getAgent().getMatricule())
        ));
    }
}
