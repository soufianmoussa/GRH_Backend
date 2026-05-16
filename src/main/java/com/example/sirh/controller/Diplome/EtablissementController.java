package com.example.sirh.controller.Diplome;

import com.example.sirh.criteria.Diplome.EtablissementCriteria;
import com.example.sirh.dto.Diplome.EtablissementCreateUpdateRequest;
import com.example.sirh.dto.Diplome.EtablissementDto;
import com.example.sirh.service.Diplome.EtablissementService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/etablissements")
@RequiredArgsConstructor
public class EtablissementController {

    private final EtablissementService service;

    @GetMapping
    public Page<EtablissementDto> getAll(EtablissementCriteria criteria, Pageable pageable) {
        return service.findAll(criteria, pageable);
    }

    @GetMapping("/{id}")
    public EtablissementDto getById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    public EtablissementDto create(@Valid @RequestBody EtablissementCreateUpdateRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public EtablissementDto update(@PathVariable Long id,
                                    @Valid @RequestBody EtablissementCreateUpdateRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
