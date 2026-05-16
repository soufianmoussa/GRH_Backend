package com.example.sirh.modules.organization.controller;

import com.example.sirh.modules.organization.criteria.ResponsableUniteCriteria;
import com.example.sirh.modules.organization.dto.ResponsableUniteCreateUpdateRequest;
import com.example.sirh.modules.organization.dto.ResponsableUniteDto;
import com.example.sirh.modules.organization.service.ResponsableUniteService;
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