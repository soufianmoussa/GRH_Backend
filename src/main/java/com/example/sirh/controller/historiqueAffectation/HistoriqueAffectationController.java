package com.example.sirh.controller.historiqueAffectation;

import com.example.sirh.criteria.historiqueAffectation.HistoriqueAffectationCriteria;
import com.example.sirh.dto.historiqueAffectation.HistoriqueAffectationCreateUpdateRequest;
import com.example.sirh.dto.historiqueAffectation.HistoriqueAffectationDto;
import com.example.sirh.service.historiqueAffectation.HistoriqueAffectationService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/historique-affectations")
@RequiredArgsConstructor
public class HistoriqueAffectationController {

    private final HistoriqueAffectationService service;

    @GetMapping
    public Page<HistoriqueAffectationDto> findAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,

            @RequestParam(required = false) String global,

            @RequestParam(required = false) String matricule,
            @RequestParam(required = false) String ancienneImpBudg,
            @RequestParam(required = false) String ancienneLocalite,
            @RequestParam(required = false) String nouvelleImpBudg,
            @RequestParam(required = false) String nouvelleLocalite,

            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateEffetFrom,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateEffetTo
    ) {
        HistoriqueAffectationCriteria criteria = HistoriqueAffectationCriteria.builder()
                .global(global)
                .matricule(matricule)
                .ancienneImpBudg(ancienneImpBudg)
                .ancienneLocalite(ancienneLocalite)
                .nouvelleImpBudg(nouvelleImpBudg)
                .nouvelleLocalite(nouvelleLocalite)
                .dateEffetFrom(dateEffetFrom)
                .dateEffetTo(dateEffetTo)
                .build();

        return service.findAll(criteria, PageRequest.of(page, size, Sort.by("id").descending()));
    }

    @GetMapping("/{id}")
    public HistoriqueAffectationDto findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    public HistoriqueAffectationDto create(@RequestBody HistoriqueAffectationCreateUpdateRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public HistoriqueAffectationDto update(@PathVariable Long id,
                                           @RequestBody HistoriqueAffectationCreateUpdateRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}