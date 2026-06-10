package com.example.sirh.modules.career.controller;

import com.example.sirh.modules.career.criteria.SanctionCriteria;
import com.example.sirh.modules.career.dto.ActTransitionRequest;
import com.example.sirh.modules.career.dto.SanctionCreateUpdateRequest;
import com.example.sirh.modules.career.dto.SanctionDto;
import com.example.sirh.modules.career.enums.ActStatus;
import com.example.sirh.modules.career.enums.SanctionType;
import com.example.sirh.modules.career.service.SanctionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;

/**
 * API REST des sanctions disciplinaires : CRUD + transitions de workflow
 * + données de référence (types, statuts) pour le formulaire.
 */
@RestController
@RequestMapping("/api/actes/sanctions")
@RequiredArgsConstructor
public class SanctionController {

    private final SanctionService service;

    // ---- Lecture ----
    @GetMapping
    public List<SanctionDto> search(SanctionCriteria criteria) {
        return service.search(criteria);
    }

    @GetMapping("/me")
    public List<SanctionDto> searchMine(SanctionCriteria criteria) {
        return service.searchMine(criteria);
    }

    @GetMapping("/{id}")
    public SanctionDto getById(@PathVariable Long id) {
        return service.getById(id);
    }

    // ---- Écriture ----
    @PostMapping
    public SanctionDto create(@Valid @RequestBody SanctionCreateUpdateRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public SanctionDto update(@PathVariable Long id,
                              @Valid @RequestBody SanctionCreateUpdateRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

    // ---- Workflow ----
    @PostMapping("/{id}/submit")
    public SanctionDto submit(@PathVariable Long id) {
        return service.submit(id);
    }

    @PostMapping("/{id}/validate")
    public SanctionDto validate(@PathVariable Long id) {
        return service.validate(id);
    }

    @PostMapping("/{id}/reject")
    public SanctionDto reject(@PathVariable Long id, @RequestBody ActTransitionRequest request) {
        return service.reject(id, request.getReason());
    }

    @PostMapping("/{id}/cancel")
    public SanctionDto cancel(@PathVariable Long id) {
        return service.cancel(id);
    }

    @PostMapping("/{id}/apply")
    public SanctionDto apply(@PathVariable Long id) {
        return service.apply(id);
    }

    // ---- Données de référence (formulaire) ----
    public record EnumOption(String value, String label, Integer degre) {}

    @GetMapping("/types")
    public List<EnumOption> sanctionTypes() {
        return Arrays.stream(SanctionType.values())
                .map(t -> new EnumOption(t.name(), t.getLabel(), t.getDegre()))
                .toList();
    }

    @GetMapping("/statuses")
    public List<EnumOption> statuses() {
        return Arrays.stream(ActStatus.values())
                .map(s -> new EnumOption(s.name(), s.getLabel(), null))
                .toList();
    }
}
