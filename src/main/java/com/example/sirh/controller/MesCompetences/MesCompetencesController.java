package com.example.sirh.controller.MesCompetences;

import com.example.sirh.criteria.MesCompetences.MesCompetencesCriteria;
import com.example.sirh.dto.MesCompetences.MesCompetencesCreateUpdateRequest;
import com.example.sirh.dto.MesCompetences.MesCompetencesDto;
import com.example.sirh.service.MesCompetences.MesCompetencesService;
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