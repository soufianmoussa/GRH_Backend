package com.example.sirh.controller.gestionDesMaternite;


import com.example.sirh.criteria.gestionDesMaternite.CongeMaterniteCriteria;
import com.example.sirh.dto.gestionDesMaternite.CongeMaterniteCreateUpdateRequest;
import com.example.sirh.dto.gestionDesMaternite.CongeMaterniteDto;
import com.example.sirh.service.gestionDesMaternite.CongeMaterniteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/conges-maternite")
@RequiredArgsConstructor
public class CongeMaterniteController {

    private final CongeMaterniteService service;

    @GetMapping
    public Page<CongeMaterniteDto> getAll(CongeMaterniteCriteria criteria, Pageable pageable) {
        return service.findAll(criteria, pageable);
    }

    @GetMapping("/{id}")
    public CongeMaterniteDto getById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    public CongeMaterniteDto create(@Valid @RequestBody CongeMaterniteCreateUpdateRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public CongeMaterniteDto update(@PathVariable Long id,
                                    @Valid @RequestBody CongeMaterniteCreateUpdateRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}

