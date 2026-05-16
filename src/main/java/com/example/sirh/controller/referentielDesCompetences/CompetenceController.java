package com.example.sirh.controller.referentielDesCompetences;

import com.example.sirh.criteria.referentielDesCompetences.CompetenceCriteria;
import com.example.sirh.dto.referentielDesCompetences.CompetenceCreateUpdateRequest;
import com.example.sirh.dto.referentielDesCompetences.CompetenceDto;
import com.example.sirh.service.referentielDesCompetences.CompetenceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/competences")
@RequiredArgsConstructor
public class CompetenceController {

    private final CompetenceService service;

    @GetMapping
    public Page<CompetenceDto> getAll(CompetenceCriteria criteria, Pageable pageable) {
        return service.findAll(criteria, pageable);
    }

    @GetMapping("/{id}")
    public CompetenceDto getById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    public CompetenceDto create(@Valid @RequestBody CompetenceCreateUpdateRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public CompetenceDto update(@PathVariable Long id, @Valid @RequestBody CompetenceCreateUpdateRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
