package com.example.sirh.modules.reference.controller;

import com.example.sirh.modules.reference.criteria.FamilleEmploiCriteria;
import com.example.sirh.modules.reference.dto.FamilleEmploiCreateUpdateRequest;
import com.example.sirh.modules.reference.dto.FamilleEmploiDto;
import com.example.sirh.modules.reference.service.FamilleEmploiService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/familles-emploi")
@RequiredArgsConstructor
public class FamilleEmploiController {

    private final FamilleEmploiService service;

    @GetMapping
    public Page<FamilleEmploiDto> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(required = false) String global
    ) {
        FamilleEmploiCriteria criteria = FamilleEmploiCriteria.builder()
                .global(global)
                .build();

        return service.findAll(criteria, PageRequest.of(page, size));
    }

    @GetMapping("/{id}")
    public FamilleEmploiDto getById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    public FamilleEmploiDto create(@RequestBody FamilleEmploiCreateUpdateRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public FamilleEmploiDto update(@PathVariable Long id,
                                   @RequestBody FamilleEmploiCreateUpdateRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
