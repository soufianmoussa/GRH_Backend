package com.example.sirh.controller.demandesConges;

import com.example.sirh.criteria.demandesConges.DemandeCongeCriteria;
import com.example.sirh.dto.demandesConges.DemandeCongeCreateUpdateRequest;
import com.example.sirh.dto.demandesConges.DemandeCongeDto;
import com.example.sirh.service.demandesConges.DemandeCongeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/demandes-conges")
@RequiredArgsConstructor
public class DemandeCongeController {

    private final DemandeCongeService service;

    @GetMapping
    public Page<DemandeCongeDto> getAll(DemandeCongeCriteria criteria, Pageable pageable) {
        return service.findAll(criteria, pageable);
    }

    @GetMapping("/{id}")
    public DemandeCongeDto getById(@PathVariable Long id) {
        return service.findById(id);
    }

    @GetMapping("/agent/{agentId}")
    public List<DemandeCongeDto> getByAgent(@PathVariable Long agentId) {
        return service.findByAgent(agentId);
    }

    @PostMapping
    public DemandeCongeDto create(@Valid @RequestBody DemandeCongeCreateUpdateRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public DemandeCongeDto update(@PathVariable Long id,
                                  @Valid @RequestBody DemandeCongeCreateUpdateRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

    // ── Workflow transitions ──

    @PostMapping("/{id}/approve")
    public DemandeCongeDto approve(@PathVariable Long id) {
        return service.approve(id);
    }

    @PostMapping("/{id}/reject")
    public DemandeCongeDto reject(@PathVariable Long id) {
        return service.reject(id);
    }

    @PostMapping("/{id}/cancel")
    public DemandeCongeDto cancel(@PathVariable Long id) {
        return service.cancel(id);
    }
}
