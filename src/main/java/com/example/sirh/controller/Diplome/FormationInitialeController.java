package com.example.sirh.controller.Diplome;

import com.example.sirh.criteria.Diplome.FormationInitialeCriteria;
import com.example.sirh.dto.Diplome.FormationInitialeCreateUpdateRequest;
import com.example.sirh.dto.Diplome.FormationInitialeDto;
import com.example.sirh.service.Diplome.FormationInitialeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/formations-initiales")
@RequiredArgsConstructor
public class FormationInitialeController {

    private final FormationInitialeService service;

    @GetMapping
    public Page<FormationInitialeDto> getAll(FormationInitialeCriteria criteria, Pageable pageable) {
        return service.findAll(criteria, pageable);
    }

    @GetMapping("/{id}")
    public FormationInitialeDto getById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    public FormationInitialeDto create(@Valid @RequestBody FormationInitialeCreateUpdateRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public FormationInitialeDto update(@PathVariable Long id,
                                        @Valid @RequestBody FormationInitialeCreateUpdateRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
