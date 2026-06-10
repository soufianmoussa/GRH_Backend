package com.example.sirh.modules.organization.controller;

import com.example.sirh.modules.organization.criteria.HistoriqueAffectationCriteria;
import com.example.sirh.modules.organization.dto.AuditCenterStatsDto;
import com.example.sirh.modules.organization.dto.HistoriqueAffectationCreateUpdateRequest;
import com.example.sirh.modules.organization.dto.HistoriqueAffectationDto;
import com.example.sirh.modules.organization.dto.HistoriqueAffectationTimelineDto;
import com.example.sirh.modules.organization.enums.MouvementType;
import com.example.sirh.modules.organization.enums.StatutAffectation;
import com.example.sirh.modules.organization.service.HistoriqueAffectationService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/historique-affectations")
@RequiredArgsConstructor
public class HistoriqueAffectationController {

    private final HistoriqueAffectationService service;

    @GetMapping
    public Page<HistoriqueAffectationDto> findAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,

            @RequestParam(required = false) String global,
            @RequestParam(required = false) Long agentId,
            @RequestParam(required = false) String matricule,
            @RequestParam(required = false) Long uniteId,
            @RequestParam(required = false) Long posteId,
            @RequestParam(required = false) MouvementType type,
            @RequestParam(required = false) StatutAffectation statut,
            @RequestParam(required = false) String performedBy,

            @RequestParam(required = false) String ancienneImpBudg,
            @RequestParam(required = false) String ancienneLocalite,
            @RequestParam(required = false) String nouvelleImpBudg,
            @RequestParam(required = false) String nouvelleLocalite,

            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateEffetFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateEffetTo
    ) {
        HistoriqueAffectationCriteria criteria = buildCriteria(
                global, agentId, matricule, uniteId, posteId, type, statut, performedBy,
                ancienneImpBudg, ancienneLocalite, nouvelleImpBudg, nouvelleLocalite,
                dateEffetFrom, dateEffetTo);

        Sort sort = Sort.by("dateEffet").descending().and(Sort.by("id").descending());
        return service.findAll(criteria, PageRequest.of(page, size, sort));
    }

    @GetMapping("/stats")
    public AuditCenterStatsDto getStats(
            @RequestParam(required = false) String global,
            @RequestParam(required = false) Long agentId,
            @RequestParam(required = false) String matricule,
            @RequestParam(required = false) Long uniteId,
            @RequestParam(required = false) Long posteId,
            @RequestParam(required = false) MouvementType type,
            @RequestParam(required = false) StatutAffectation statut,
            @RequestParam(required = false) String performedBy,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateEffetFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateEffetTo
    ) {
        HistoriqueAffectationCriteria criteria = buildCriteria(
                global, agentId, matricule, uniteId, posteId, type, statut, performedBy,
                null, null, null, null, dateEffetFrom, dateEffetTo);
        return service.getStats(criteria);
    }

    @GetMapping("/export")
    public ResponseEntity<byte[]> export(
            @RequestParam(required = false) String global,
            @RequestParam(required = false) Long agentId,
            @RequestParam(required = false) String matricule,
            @RequestParam(required = false) Long uniteId,
            @RequestParam(required = false) Long posteId,
            @RequestParam(required = false) MouvementType type,
            @RequestParam(required = false) StatutAffectation statut,
            @RequestParam(required = false) String performedBy,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateEffetFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateEffetTo
    ) {
        HistoriqueAffectationCriteria criteria = buildCriteria(
                global, agentId, matricule, uniteId, posteId, type, statut, performedBy,
                null, null, null, null, dateEffetFrom, dateEffetTo);
        byte[] body = service.exportExcel(criteria);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"audit-affectations.xlsx\"")
                .contentType(MediaType.parseMediaType(
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
                .body(body);
    }

    @GetMapping("/agent/{agentId}/timeline")
    public List<HistoriqueAffectationTimelineDto> getAgentTimeline(@PathVariable Long agentId) {
        return service.getAgentTimeline(agentId);
    }

    @GetMapping("/{id}")
    public HistoriqueAffectationDto findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    public HistoriqueAffectationDto create(@RequestBody HistoriqueAffectationCreateUpdateRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public HistoriqueAffectationDto update(@PathVariable Long id,
                                           @RequestBody HistoriqueAffectationCreateUpdateRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

    private static HistoriqueAffectationCriteria buildCriteria(
            String global, Long agentId, String matricule, Long uniteId, Long posteId,
            MouvementType type, StatutAffectation statut, String performedBy,
            String ancienneImpBudg, String ancienneLocalite, String nouvelleImpBudg, String nouvelleLocalite,
            LocalDate dateEffetFrom, LocalDate dateEffetTo
    ) {
        return HistoriqueAffectationCriteria.builder()
                .global(global)
                .agentId(agentId)
                .matricule(matricule)
                .uniteId(uniteId)
                .posteId(posteId)
                .type(type)
                .statut(statut)
                .performedBy(performedBy)
                .ancienneImpBudg(ancienneImpBudg)
                .ancienneLocalite(ancienneLocalite)
                .nouvelleImpBudg(nouvelleImpBudg)
                .nouvelleLocalite(nouvelleLocalite)
                .dateEffetFrom(dateEffetFrom)
                .dateEffetTo(dateEffetTo)
                .build();
    }
}
