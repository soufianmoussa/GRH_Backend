package com.example.sirh.controller.gestionOrganisationelle;

import com.example.sirh.criteria.gestionOrganisationelle.AffectationAgentPosteCriteria;
import com.example.sirh.dto.agent.AgentDTO;
import com.example.sirh.dto.gestionOrganisationelle.AffectationAgentPosteCreateRequest;
import com.example.sirh.dto.gestionOrganisationelle.AffectationAgentPosteDto;
import com.example.sirh.dto.gestionOrganisationelle.AffectationAgentPosteUpdateRequest;
import com.example.sirh.dto.gestionOrganisationelle.CloseAffectationRequest;
import com.example.sirh.dto.gestionOrganisationelle.PosteDto;
import com.example.sirh.service.gestionOrganisationelle.AffectationAgentPosteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/affectations-agent-poste")
@RequiredArgsConstructor
public class AffectationAgentPosteController {

    private final AffectationAgentPosteService service;

    @GetMapping
    public Page<AffectationAgentPosteDto> getAll(AffectationAgentPosteCriteria criteria, Pageable pageable) {
        return service.findAll(criteria, pageable);
    }

    @GetMapping("/stats")
    public Map<String, Long> getStats() {
        return service.getStats();
    }

    @GetMapping("/available-agents")
    public List<AgentDTO> getAvailableAgents() {
        return service.findAvailableAgents();
    }

    @GetMapping("/available-postes")
    public List<PosteDto> getAvailablePostes() {
        return service.findAvailablePostes();
    }

    @GetMapping("/{id}")
    public AffectationAgentPosteDto getById(@PathVariable Long id) {
        return service.findById(id);
    }

    @GetMapping("/agent/{agentId}")
    public List<AffectationAgentPosteDto> getByAgent(@PathVariable Long agentId) {
        return service.findByAgent(agentId);
    }

    @GetMapping("/poste/{posteId}")
    public List<AffectationAgentPosteDto> getByPoste(@PathVariable Long posteId) {
        return service.findByPoste(posteId);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AffectationAgentPosteDto create(@Valid @RequestBody AffectationAgentPosteCreateRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public AffectationAgentPosteDto update(@PathVariable Long id,
                                           @Valid @RequestBody AffectationAgentPosteUpdateRequest request) {
        return service.update(id, request);
    }

    @PatchMapping("/{id}/close")
    public AffectationAgentPosteDto close(@PathVariable Long id,
                                          @Valid @RequestBody CloseAffectationRequest request) {
        return service.close(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
