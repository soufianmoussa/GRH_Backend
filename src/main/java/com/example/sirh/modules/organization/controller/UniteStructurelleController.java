package com.example.sirh.modules.organization.controller;

import com.example.sirh.modules.organization.criteria.UniteStructurelleCriteria;
import com.example.sirh.modules.organization.dto.OrganigrammeNodeDto;
import com.example.sirh.modules.organization.dto.UniteStructurelleCreateUpdateRequest;
import com.example.sirh.modules.organization.dto.UniteStructurelleDto;
import com.example.sirh.modules.organization.service.OrganigrammeService;
import com.example.sirh.modules.organization.service.UniteStructurelleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/gestion-organisationelle/unites-structurelles")
@RequiredArgsConstructor
public class UniteStructurelleController {

    private final UniteStructurelleService service;
    private final OrganigrammeService organigrammeService;

    @GetMapping
    public Page<UniteStructurelleDto> getAll(UniteStructurelleCriteria criteria, Pageable pageable) {
        return service.findAll(criteria, pageable);
    }

    @GetMapping("/organigramme")
    public List<OrganigrammeNodeDto> getOrganigramme() {
        return organigrammeService.getOrganigramme();
    }

    @GetMapping("/{id}")
    public UniteStructurelleDto getById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    public UniteStructurelleDto create(@Valid @RequestBody UniteStructurelleCreateUpdateRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public UniteStructurelleDto update(@PathVariable Long id,
                                       @Valid @RequestBody UniteStructurelleCreateUpdateRequest request) {
        return service.update(id, request);
    }

    @PatchMapping("/{id}/archive")
    public UniteStructurelleDto archive(@PathVariable Long id) {
        return service.archive(id);
    }

    @PatchMapping("/{id}/restore")
    public UniteStructurelleDto restore(@PathVariable Long id) {
        return service.restore(id);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}