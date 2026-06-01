package com.example.sirh.modules.agent.controller;

import com.example.sirh.modules.agent.criteria.AgentCriteria;
import com.example.sirh.modules.agent.dto.*;
import com.example.sirh.modules.agent.service.AgentCreationService;
import com.example.sirh.modules.agent.service.AgentSelfEditService;
import com.example.sirh.modules.agent.service.AgentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/agents")
@RequiredArgsConstructor
public class AgentController {

    private final AgentService agentService;
    private final AgentCreationService agentCreationService;
    private final AgentSelfEditService agentSelfEditService;

    @PostMapping
    public ResponseEntity<AgentDTO> create(@RequestBody AgentDTO dto) {
        return ResponseEntity.ok(agentService.create(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<AgentDTO> update(@PathVariable Long id, @RequestBody AgentDTO dto) {
        return ResponseEntity.ok(agentService.update(id, dto));
    }

    @GetMapping("/{id}")
    public ResponseEntity<AgentDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(agentService.findById(id));
    }

    @GetMapping
    public ResponseEntity<List<AgentDTO>> findAll() {
        return ResponseEntity.ok(agentService.findAll());
    }

    @PostMapping("/search")
    public ResponseEntity<List<AgentDTO>> search(@RequestBody AgentCriteria criteria) {
        return ResponseEntity.ok(agentService.search(criteria));
    }

    @GetMapping("/unite/{uniteId}")
    public ResponseEntity<List<AgentDTO>> findAgentsByUniteId(@PathVariable Long uniteId) {
        return ResponseEntity.ok(agentService.findAgentsByUniteId(uniteId));
    }

    @GetMapping("/{id}/can-delete")
    public ResponseEntity<java.util.Map<String, Object>> canDelete(@PathVariable Long id) {
        boolean assigned = agentService.isAssignedToPoste(id);
        return ResponseEntity.ok(java.util.Map.of(
                "canDelete", !assigned,
                "reason", assigned
                        ? "Cet agent est actuellement affecte a un poste. Veuillez le desaffecter avant de le supprimer."
                        : ""
        ));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        agentService.delete(id);
        return ResponseEntity.noContent().build();
    }

    // =========================================================================
    // Workflow wizard : création/édition/lecture complète à partir d'un matricule
    // =========================================================================

    /**
     * @deprecated Direct agent creation is being phased out. New agents must go through
     * {@code POST /api/admin/onboardings/initialize}, which allocates the matricule, creates
     * the agent + user account, and issues the activation invitation atomically.
     * <p>
     * TODO(post-release): the dossier-agent wizard is the last frontend caller. Remove this
     * endpoint and {@code AgentCreationService.createFull(...)} once that wizard migrates
     * to the onboarding initialize flow.
     */
    @Deprecated
    @PostMapping("/full")
    public ResponseEntity<AgentFullDto> createFull(@Valid @RequestBody AgentCreateRequest request) {
        return ResponseEntity.ok(agentCreationService.createFull(request));
    }

    @PutMapping("/{id}/full")
    public ResponseEntity<AgentFullDto> updateFull(@PathVariable Long id,
                                                   @Valid @RequestBody AgentCreateRequest request) {
        return ResponseEntity.ok(agentCreationService.updateFull(id, request));
    }

    @GetMapping("/{id}/full")
    public ResponseEntity<AgentFullDto> getFullById(@PathVariable Long id) {
        return ResponseEntity.ok(agentCreationService.findFullById(id));
    }

    @GetMapping("/{id}/travail")
    public ResponseEntity<AgentTravailDto> getTravail(@PathVariable Long id) {
        return ResponseEntity.ok(agentService.findTravail(id));
    }

    // =========================================================================
    // Agent self-edit (adresse & coordonnees professionnelles)
    // =========================================================================

    @PutMapping("/me/adresses")
    public ResponseEntity<List<AdresseDto>> updateMyAdresses(@Valid @RequestBody List<AdresseDto> adresses) {
        return ResponseEntity.ok(agentSelfEditService.updateMyAdresses(adresses));
    }

    @PutMapping("/me/coordonnees-professionnelles")
    public ResponseEntity<CoordonneesProfessionnellesDto> updateMyCoordonneesPro(
            @Valid @RequestBody CoordonneesProfessionnellesDto dto) {
        return ResponseEntity.ok(agentSelfEditService.updateMyCoordonneesPro(dto));
    }
}