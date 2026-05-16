package com.example.sirh.controller.InitialisationMatricules;


import com.example.sirh.criteria.InitialisationMatricules.MatriculeCriteria;
import com.example.sirh.dto.InitialisationMatricules.MatriculeCreateUpdateRequest;
import com.example.sirh.dto.InitialisationMatricules.MatriculeDto;
import com.example.sirh.service.InitialisationMatricules.MatriculeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/matricules")
@RequiredArgsConstructor
public class MatriculeController {

    private final MatriculeService service;

    // GET with criteria + pagination
    // مثال: /api/matricules?page=0&size=10&matricule=0001&nom=omar
    @GetMapping
    public Page<MatriculeDto> getAll(MatriculeCriteria criteria, Pageable pageable) {
        return service.findAll(criteria, pageable);
    }

    @GetMapping("/available")
    public List<MatriculeDto> getAvailable() {
        return service.findAvailable();
    }

    @GetMapping("/{id}")
    public MatriculeDto getById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    public MatriculeDto create(@Valid @RequestBody MatriculeCreateUpdateRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public MatriculeDto update(@PathVariable Long id,
                               @Valid @RequestBody MatriculeCreateUpdateRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
