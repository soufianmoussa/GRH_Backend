package com.example.sirh.modules.diplomas.controller;

import com.example.sirh.modules.diplomas.criteria.TypeEtablissementCriteria;
import com.example.sirh.modules.diplomas.dto.TypeEtablissementCreateUpdateRequest;
import com.example.sirh.modules.diplomas.dto.TypeEtablissementDto;
import com.example.sirh.modules.diplomas.service.TypeEtablissementService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/types-etablissement")
@RequiredArgsConstructor
public class TypeEtablissementController {

    private final TypeEtablissementService service;

    @GetMapping
    public Page<TypeEtablissementDto> getAll(TypeEtablissementCriteria criteria, Pageable pageable) {
        return service.findAll(criteria, pageable);
    }

    @GetMapping("/{id}")
    public TypeEtablissementDto getById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    public TypeEtablissementDto create(@Valid @RequestBody TypeEtablissementCreateUpdateRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public TypeEtablissementDto update(@PathVariable Long id,
                                       @Valid @RequestBody TypeEtablissementCreateUpdateRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
