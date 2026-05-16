package com.example.sirh.controller.famille_professionnelle;

import com.example.sirh.criteria.famille_professionnelle.SousFamilleCriteria;
import com.example.sirh.dto.famille_professionnelle.SousFamilleCreateUpdateRequest;
import com.example.sirh.dto.famille_professionnelle.SousFamilleDto;
import com.example.sirh.service.famille_professionnelle.SousFamilleService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/sous-familles")
@RequiredArgsConstructor
public class SousFamilleController {

    private final SousFamilleService service;

    @GetMapping
    public Page<SousFamilleDto> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(required = false) String global,
            @RequestParam(required = false) Long familleProfessionnelleId
    ) {
        SousFamilleCriteria criteria = SousFamilleCriteria.builder()
                .global(global)
                .familleProfessionnelleId(familleProfessionnelleId)
                .build();

        return service.findAll(criteria, PageRequest.of(page, size));
    }

    @GetMapping("/{id}")
    public SousFamilleDto getById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    public SousFamilleDto create(@RequestBody SousFamilleCreateUpdateRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public SousFamilleDto update(@PathVariable Long id,
                                 @RequestBody SousFamilleCreateUpdateRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
