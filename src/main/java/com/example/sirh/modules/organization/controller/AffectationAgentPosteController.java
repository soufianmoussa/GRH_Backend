package com.example.sirh.modules.organization.controller;

import com.example.sirh.modules.organization.criteria.AffectationAgentPosteCriteria;
import com.example.sirh.modules.agent.dto.AgentDTO;
import com.example.sirh.modules.organization.dto.AffectationAgentPosteCreateRequest;
import com.example.sirh.modules.organization.dto.AffectationAgentPosteDto;
import com.example.sirh.modules.organization.dto.AffectationAgentPosteUpdateRequest;
import com.example.sirh.modules.organization.dto.CloseAffectationRequest;
import com.example.sirh.modules.organization.dto.PosteDto;
import com.example.sirh.modules.organization.dto.TransferAffectationRequest;
import com.example.sirh.modules.organization.service.AffectationAgentPosteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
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

    @GetMapping("/export")
    public ResponseEntity<byte[]> export(AffectationAgentPosteCriteria criteria) {
        byte[] body = service.exportExcel(criteria);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"historique-affectations.xlsx\"")
                .contentType(MediaType.parseMediaType(
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(body);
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

    @PostMapping("/transfer")
    public AffectationAgentPosteDto transfer(@Valid @RequestBody TransferAffectationRequest request) {
        return service.transfer(request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
