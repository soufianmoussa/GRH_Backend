package com.example.sirh.controller.famille_professionnelle;

import com.example.sirh.criteria.famille_professionnelle.FamilleProfessionnelleCriteria;
import com.example.sirh.dto.famille_professionnelle.FamilleProfessionnelleCreateUpdateRequest;
import com.example.sirh.dto.famille_professionnelle.FamilleProfessionnelleDto;
import com.example.sirh.service.famille_professionnelle.FamilleProfessionnelleService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/familles-professionnelles")
@RequiredArgsConstructor
public class FamilleProfessionnelleController {

    private final FamilleProfessionnelleService service;

    @GetMapping
    public Page<FamilleProfessionnelleDto> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(required = false) String global
    ) {
        FamilleProfessionnelleCriteria criteria = FamilleProfessionnelleCriteria.builder()
                .global(global)
                .build();

        return service.findAll(criteria, PageRequest.of(page, size));
    }

    @GetMapping("/{id}")
    public FamilleProfessionnelleDto getById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    public FamilleProfessionnelleDto create(@RequestBody FamilleProfessionnelleCreateUpdateRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public FamilleProfessionnelleDto update(@PathVariable Long id,
                                            @RequestBody FamilleProfessionnelleCreateUpdateRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
