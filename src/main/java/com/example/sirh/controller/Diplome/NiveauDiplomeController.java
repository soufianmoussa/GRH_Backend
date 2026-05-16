package com.example.sirh.controller.Diplome;

import com.example.sirh.criteria.Diplome.NiveauDiplomeCriteria;
import com.example.sirh.dto.Diplome.NiveauDiplomeCreateUpdateRequest;
import com.example.sirh.dto.Diplome.NiveauDiplomeDto;
import com.example.sirh.service.Diplome.NiveauDiplomeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/niveaux-diplome")
@RequiredArgsConstructor
public class NiveauDiplomeController {

    private final NiveauDiplomeService service;

    @GetMapping
    public Page<NiveauDiplomeDto> getAll(NiveauDiplomeCriteria criteria, Pageable pageable) {
        return service.findAll(criteria, pageable);
    }

    @GetMapping("/{id}")
    public NiveauDiplomeDto getById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    public NiveauDiplomeDto create(@Valid @RequestBody NiveauDiplomeCreateUpdateRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public NiveauDiplomeDto update(@PathVariable Long id,
                                    @Valid @RequestBody NiveauDiplomeCreateUpdateRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
