package com.example.sirh.modules.payroll.controller;

import com.example.sirh.modules.payroll.criteria.PrimeCriteria;
import com.example.sirh.modules.payroll.dto.PrimeCreateUpdateRequest;
import com.example.sirh.modules.payroll.dto.PrimeDto;
import com.example.sirh.modules.payroll.service.PrimeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/primes")
@RequiredArgsConstructor
public class PrimeController {

    private final PrimeService service;

    @GetMapping
    public Page<PrimeDto> getAll(PrimeCriteria criteria, Pageable pageable) {
        return service.findAll(criteria, pageable);
    }

    @GetMapping("/{id}")
    public PrimeDto getById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    public PrimeDto create(@Valid @RequestBody PrimeCreateUpdateRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public PrimeDto update(@PathVariable Long id,
                           @Valid @RequestBody PrimeCreateUpdateRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
