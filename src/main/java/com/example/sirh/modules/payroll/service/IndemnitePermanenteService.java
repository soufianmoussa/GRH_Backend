package com.example.sirh.modules.payroll.service;



import com.example.sirh.modules.agent.entity.Agent;
import com.example.sirh.modules.agent.repository.AgentRepository;
import com.example.sirh.modules.auth.client.UserServiceClient;
import com.example.sirh.modules.payroll.criteria.SearchCriteria;
import com.example.sirh.modules.payroll.dto.IndemnitePermanenteDto;
import com.example.sirh.modules.payroll.dto.IndemnitePermanenteWithUserDto;
import com.example.sirh.modules.payroll.dto.UserDto;
import com.example.sirh.modules.payroll.entity.IndemnitePermanente;
import com.example.sirh.shared.exception.BadRequestException;
import com.example.sirh.shared.exception.ResourceNotFoundException;
import com.example.sirh.modules.payroll.mapper.IndemnitePermanenteMapper;
import com.example.sirh.modules.payroll.repository.IndemnitePermanenteRepository;
import com.example.sirh.modules.payroll.specification.IndemnitePermanenteSpecification;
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
