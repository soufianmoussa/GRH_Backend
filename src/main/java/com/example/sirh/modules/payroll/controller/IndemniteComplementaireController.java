package com.example.sirh.modules.payroll.controller;


import com.example.sirh.modules.payroll.criteria.SearchCriteria;
import com.example.sirh.modules.payroll.dto.IndemniteComplementaireDto;
import com.example.sirh.modules.payroll.service.IndemniteComplementaireService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/indemnites-complementaires")
@RequiredArgsConstructor
public class IndemniteComplementaireController {

    private final IndemniteComplementaireService service;

    @GetMapping
    public List<IndemniteComplementaireDto> getAll() { return service.getAll(); }

    @GetMapping("/{id}")
    public IndemniteComplementaireDto getById(@PathVariable Long id) { return service.getById(id); }

    @PostMapping
    public IndemniteComplementaireDto create(@RequestBody IndemniteComplementaireDto dto) { return service.create(dto); }

    @PutMapping("/{id}")
    public IndemniteComplementaireDto update(@PathVariable Long id, @RequestBody IndemniteComplementaireDto dto) {
        return service.update(id, dto);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) { service.delete(id); }

    @PostMapping("/search")
    public ResponseEntity<Page<?>> search(@RequestBody SearchCriteria criteria, Pageable pageable) {
        return ResponseEntity.ok(service.search(criteria, pageable));
    }
}
