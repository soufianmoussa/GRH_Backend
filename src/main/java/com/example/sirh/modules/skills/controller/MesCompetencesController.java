package com.example.sirh.modules.skills.controller;

import com.example.sirh.modules.skills.criteria.MesCompetencesCriteria;
import com.example.sirh.modules.skills.dto.MesCompetencesCreateUpdateRequest;
import com.example.sirh.modules.skills.dto.MesCompetencesDto;
import com.example.sirh.modules.skills.service.MesCompetencesService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/mes-competences")
@RequiredArgsConstructor
public class MesCompetencesController {

    private final MesCompetencesService service;

    @GetMapping
    public Page<MesCompetencesDto> getAll(MesCompetencesCriteria criteria, Pageable pageable) {
        return service.findAll(criteria, pageable);
    }

    @GetMapping("/{id}")
    public MesCompetencesDto getById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    public MesCompetencesDto create(@Valid @RequestBody MesCompetencesCreateUpdateRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public MesCompetencesDto update(@PathVariable Long id,
                                    @Valid @RequestBody MesCompetencesCreateUpdateRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}