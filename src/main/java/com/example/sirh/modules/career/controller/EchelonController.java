package com.example.sirh.modules.career.controller;

import com.example.sirh.modules.career.criteria.EchelonCriteria;
import com.example.sirh.modules.career.dto.EchelonCreateUpdateRequest;
import com.example.sirh.modules.career.dto.EchelonDto;
import com.example.sirh.modules.career.service.EchelonService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/echelons")
@RequiredArgsConstructor
public class EchelonController {

    private final EchelonService service;

    @GetMapping
    public Page<EchelonDto> getAll(EchelonCriteria criteria, Pageable pageable) {
        return service.findAll(criteria, pageable);
    }

    @GetMapping("/{id}")
    public EchelonDto getById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    public EchelonDto create(@Valid @RequestBody EchelonCreateUpdateRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public EchelonDto update(@PathVariable Long id,
                             @Valid @RequestBody EchelonCreateUpdateRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
