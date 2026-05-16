package com.example.sirh.modules.diplomas.controller;

import com.example.sirh.modules.diplomas.criteria.SpecialiteCriteria;
import com.example.sirh.modules.diplomas.dto.SpecialiteCreateUpdateRequest;
import com.example.sirh.modules.diplomas.dto.SpecialiteDto;
import com.example.sirh.modules.diplomas.service.SpecialiteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/specialites")
@RequiredArgsConstructor
public class SpecialiteController {

    private final SpecialiteService service;

    @GetMapping
    public Page<SpecialiteDto> getAll(SpecialiteCriteria criteria, Pageable pageable) {
        return service.findAll(criteria, pageable);
    }

    @GetMapping("/{id}")
    public SpecialiteDto getById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    public SpecialiteDto create(@Valid @RequestBody SpecialiteCreateUpdateRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public SpecialiteDto update(@PathVariable Long id,
                                 @Valid @RequestBody SpecialiteCreateUpdateRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
