package com.example.sirh.controller.gestionOrganisationelle;

import com.example.sirh.criteria.gestionOrganisationelle.ResponsableUniteCriteria;
import com.example.sirh.dto.gestionOrganisationelle.ResponsableUniteCreateUpdateRequest;
import com.example.sirh.dto.gestionOrganisationelle.ResponsableUniteDto;
import com.example.sirh.service.gestionOrganisationelle.ResponsableUniteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/gestion-organisationelle/responsables-unite")
@RequiredArgsConstructor
public class ResponsableUniteController {

    private final ResponsableUniteService service;

    @GetMapping
    public Page<ResponsableUniteDto> getAll(ResponsableUniteCriteria criteria, Pageable pageable) {
        return service.findAll(criteria, pageable);
    }

    @GetMapping("/{id}")
    public ResponsableUniteDto getById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    public ResponsableUniteDto create(@Valid @RequestBody ResponsableUniteCreateUpdateRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public ResponsableUniteDto update(@PathVariable Long id,
                                      @Valid @RequestBody ResponsableUniteCreateUpdateRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}