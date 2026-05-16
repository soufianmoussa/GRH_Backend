package com.example.sirh.modules.leave.controller;

import com.example.sirh.modules.leave.criteria.AccidentMaladieCriteria;
import com.example.sirh.modules.leave.dto.AccidentMaladieCreateUpdateRequest;
import com.example.sirh.modules.leave.dto.AccidentMaladieDto;
import com.example.sirh.modules.leave.service.AccidentMaladieService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/accidents-maladie")
@RequiredArgsConstructor
public class AccidentMaladieController {

    private final AccidentMaladieService service;

    @GetMapping
    public Page<AccidentMaladieDto> getAll(AccidentMaladieCriteria criteria, Pageable pageable) {
        return service.findAll(criteria, pageable);
    }

    @GetMapping("/{id}")
    public AccidentMaladieDto getById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    public AccidentMaladieDto create(
            @Valid @RequestBody AccidentMaladieCreateUpdateRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public AccidentMaladieDto update(
            @PathVariable Long id,
            @Valid @RequestBody AccidentMaladieCreateUpdateRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
