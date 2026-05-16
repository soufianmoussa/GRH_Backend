package com.example.sirh.controller.PretsFinanciers;

import com.example.sirh.criteria.PretsFinanciers.PretFinancierCriteria;
import com.example.sirh.dto.PretsFinanciers.PretFinancierCreateUpdateRequest;
import com.example.sirh.dto.PretsFinanciers.PretFinancierDto;
import com.example.sirh.service.PretsFinanciers.PretFinancierService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/prets-financiers")
@RequiredArgsConstructor
public class PretFinancierController {

    private final PretFinancierService service;

    @GetMapping
    public Page<PretFinancierDto> getAll(PretFinancierCriteria criteria, Pageable pageable) {
        return service.findAll(criteria, pageable);
    }

    @GetMapping("/{id}")
    public PretFinancierDto getById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    public PretFinancierDto create(@Valid @RequestBody PretFinancierCreateUpdateRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public PretFinancierDto update(@PathVariable Long id,
                                   @Valid @RequestBody PretFinancierCreateUpdateRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
