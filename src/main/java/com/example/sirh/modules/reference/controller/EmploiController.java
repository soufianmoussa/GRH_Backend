package com.example.sirh.modules.reference.controller;

import com.example.sirh.modules.reference.criteria.EmploiCriteria;
import com.example.sirh.modules.reference.dto.EmploiCreateUpdateRequest;
import com.example.sirh.modules.reference.dto.EmploiDto;
import com.example.sirh.modules.reference.service.EmploiService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/emplois")
@RequiredArgsConstructor
public class EmploiController {

    private final EmploiService service;

    @GetMapping
    public Page<EmploiDto> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(required = false) String global,
            @RequestParam(required = false) Long familleEmploiId
    ) {
        EmploiCriteria criteria = EmploiCriteria.builder()
                .global(global)
                .familleEmploiId(familleEmploiId)
                .build();

        return service.findAll(criteria, PageRequest.of(page, size));
    }

    @GetMapping("/{id}")
    public EmploiDto getById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    public EmploiDto create(@RequestBody EmploiCreateUpdateRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public EmploiDto update(@PathVariable Long id,
                            @RequestBody EmploiCreateUpdateRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}

