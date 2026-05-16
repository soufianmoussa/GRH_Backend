package com.example.sirh.controller.gestionOrganisationelle;

import com.example.sirh.criteria.gestionOrganisationelle.FonctionCriteria;
import com.example.sirh.dto.gestionOrganisationelle.FonctionCreateUpdateRequest;
import com.example.sirh.dto.gestionOrganisationelle.FonctionDto;
import com.example.sirh.service.gestionOrganisationelle.FonctionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/fonctions")
@RequiredArgsConstructor
public class FonctionController {

    private final FonctionService service;

    @GetMapping
    public Page<FonctionDto> getAll(FonctionCriteria criteria, Pageable pageable) {
        return service.findAll(criteria, pageable);
    }

    @GetMapping("/{id}")
    public FonctionDto getById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    public FonctionDto create(@Valid @RequestBody FonctionCreateUpdateRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public FonctionDto update(@PathVariable Long id,
                              @Valid @RequestBody FonctionCreateUpdateRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
