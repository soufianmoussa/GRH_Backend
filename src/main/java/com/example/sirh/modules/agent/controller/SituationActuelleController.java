package com.example.sirh.modules.agent.controller;

import com.example.sirh.modules.agent.criteria.SituationActuelleCriteria;
import com.example.sirh.modules.agent.dto.SituationActuelleCreateUpdateRequest;
import com.example.sirh.modules.agent.dto.SituationActuelleDto;
import com.example.sirh.modules.agent.service.SituationActuelleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/situation-actuelle")
@RequiredArgsConstructor
public class SituationActuelleController {

    private final SituationActuelleService service;

    @GetMapping
    public Page<SituationActuelleDto> getAll(SituationActuelleCriteria criteria, Pageable pageable) {
        return service.findAll(criteria, pageable);
    }

    @GetMapping("/{id}")
    public SituationActuelleDto getById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    public SituationActuelleDto create(@Valid @RequestBody SituationActuelleCreateUpdateRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public SituationActuelleDto update(@PathVariable Long id,
                                       @Valid @RequestBody SituationActuelleCreateUpdateRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}