package com.example.sirh.modules.leave.controller;

import com.example.sirh.modules.leave.dto.AdjustSoldeRequest;
import com.example.sirh.modules.leave.dto.AgentSoldeSummaryDto;
import com.example.sirh.modules.leave.dto.HistoriqueSoldeCongeDto;
import com.example.sirh.modules.leave.dto.InitializeSoldeRequest;
import com.example.sirh.modules.leave.dto.SoldeCongeCreateUpdateRequest;
import com.example.sirh.modules.leave.dto.SoldeCongeDto;
import com.example.sirh.modules.leave.dto.SoldeInitializationResult;
import com.example.sirh.modules.leave.enums.LeaveType;
import com.example.sirh.modules.leave.service.SoldeCongeInitializationService;
import com.example.sirh.modules.leave.service.SoldeCongeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/soldes-conges")
@RequiredArgsConstructor
public class SoldeCongeController {

    private final SoldeCongeService service;
    private final SoldeCongeInitializationService initializationService;

    @GetMapping("/{id}")
    public SoldeCongeDto getById(@PathVariable Long id) {
        return service.findById(id);
    }

    @GetMapping("/agent/{agentId}")
    public List<SoldeCongeDto> getByAgent(@PathVariable Long agentId) {
        return service.findByAgent(agentId);
    }

    @GetMapping("/agent/{agentId}/year/{annee}")
    public List<SoldeCongeDto> getByAgentAndYear(@PathVariable Long agentId,
                                                  @PathVariable Integer annee) {
        return service.findByAgentAndYear(agentId, annee);
    }

    @GetMapping("/agent/{agentId}/year/{annee}/type/{typeConge}")
    public SoldeCongeDto getByAgentAndYearAndType(@PathVariable Long agentId,
                                                   @PathVariable Integer annee,
                                                   @PathVariable LeaveType typeConge) {
        return service.findByAgentAndYearAndType(agentId, annee, typeConge);
    }

    @PostMapping
    public SoldeCongeDto create(@Valid @RequestBody SoldeCongeCreateUpdateRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public SoldeCongeDto update(@PathVariable Long id,
                                @Valid @RequestBody SoldeCongeCreateUpdateRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

    // ─────────────── Admin management ───────────────

    /**
     * Returns one row per agent, with their leave balances by type for the given year.
     * Optional filters: search (matricule / nom / prenom), uniteId.
     */
    @GetMapping("/summary")
    public List<AgentSoldeSummaryDto> getAgentsSoldesSummary(
            @RequestParam(required = false) Integer annee,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Long uniteId) {
        return service.findAgentsSoldesSummary(annee, search, uniteId);
    }

    @PostMapping("/initialize")
    public SoldeCongeDto initialize(@Valid @RequestBody InitializeSoldeRequest request) {
        return service.initialize(request);
    }

    /**
     * Initialise automatiquement les soldes de congé (tous les types)
     * pour tous les agents existants, pour l'année donnée.
     *
     * @param annee année cible ; vide = année courante
     * @param force si {@code true}, recale également les {@code joursBase}
     *              des soldes déjà présents (sans toucher aux ajustements)
     */
    @PostMapping("/initialize-all")
    public SoldeInitializationResult initializeAll(
            @RequestParam(required = false) Integer annee,
            @RequestParam(required = false, defaultValue = "false") boolean force) {
        return initializationService.initializeForAllAgents(annee, force);
    }

    /**
     * Initialise les soldes de congé d'un agent précis pour l'année donnée.
     */
    @PostMapping("/initialize-agent/{agentId}")
    public SoldeInitializationResult initializeAgent(
            @PathVariable Long agentId,
            @RequestParam(required = false) Integer annee,
            @RequestParam(required = false, defaultValue = "false") boolean force) {
        return initializationService.initializeForAgent(agentId, annee, force);
    }

    @PostMapping("/adjust")
    public SoldeCongeDto adjust(@Valid @RequestBody AdjustSoldeRequest request) {
        return service.adjust(request);
    }

    @GetMapping("/agent/{agentId}/history")
    public List<HistoriqueSoldeCongeDto> getHistoryByAgent(@PathVariable Long agentId,
                                                            @RequestParam(required = false) Integer annee) {
        return service.findHistoryByAgent(agentId, annee);
    }
}
