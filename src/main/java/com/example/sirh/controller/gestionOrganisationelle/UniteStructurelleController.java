package com.example.sirh.controller.gestionOrganisationelle;

import com.example.sirh.criteria.gestionOrganisationelle.UniteStructurelleCriteria;
import com.example.sirh.dto.gestionOrganisationelle.OrganigrammeNodeDto;
import com.example.sirh.dto.gestionOrganisationelle.UniteStructurelleCreateUpdateRequest;
import com.example.sirh.dto.gestionOrganisationelle.UniteStructurelleDto;
import com.example.sirh.service.gestionOrganisationelle.OrganigrammeService;
import com.example.sirh.service.gestionOrganisationelle.UniteStructurelleService;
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

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}