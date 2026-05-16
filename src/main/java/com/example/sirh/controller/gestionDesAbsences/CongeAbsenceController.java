package com.example.sirh.controller.gestionDesAbsences;

import com.example.sirh.criteria.gestionDesAbsences.CongeAbsenceCriteria;
import com.example.sirh.dto.gestionDesAbsences.CongeAbsenceCreateUpdateRequest;
import com.example.sirh.dto.gestionDesAbsences.CongeAbsenceDto;
import com.example.sirh.service.gestionDesAbsences.CongeAbsenceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/conges-absence")
@RequiredArgsConstructor
public class CongeAbsenceController {

    private final CongeAbsenceService service;

    @GetMapping
    public Page<CongeAbsenceDto> getAll(CongeAbsenceCriteria criteria, Pageable pageable) {
        return service.findAll(criteria, pageable);
    }

    @GetMapping("/{id}")
    public CongeAbsenceDto getById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    public CongeAbsenceDto create(@Valid @RequestBody CongeAbsenceCreateUpdateRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public CongeAbsenceDto update(@PathVariable Long id,
                                  @Valid @RequestBody CongeAbsenceCreateUpdateRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
