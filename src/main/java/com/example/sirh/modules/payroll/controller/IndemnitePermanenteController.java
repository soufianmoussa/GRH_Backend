package com.example.sirh.modules.payroll.controller;


import com.example.sirh.modules.payroll.criteria.SearchCriteria;
import com.example.sirh.modules.payroll.dto.IndemnitePermanenteDto;
import com.example.sirh.modules.payroll.service.IndemnitePermanenteService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/indemnites-permanentes")
@RequiredArgsConstructor
public class IndemnitePermanenteController {

    private final IndemnitePermanenteService service;

    @GetMapping
    public List<IndemnitePermanenteDto> getAll() { return service.getAll(); }

    @GetMapping("/{id}")
    public IndemnitePermanenteDto getById(@PathVariable Long id) { return service.getById(id); }

    @PostMapping
    public IndemnitePermanenteDto create(@RequestBody IndemnitePermanenteDto dto) { return service.create(dto); }

    @PutMapping("/{id}")
    public IndemnitePermanenteDto update(@PathVariable Long id, @RequestBody IndemnitePermanenteDto dto) {
        return service.update(id, dto);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) { service.delete(id); }

    @PostMapping("/search")
    public ResponseEntity<Page<?>> search(@RequestBody SearchCriteria criteria, Pageable pageable) {
        return ResponseEntity.ok(service.search(criteria, pageable));
    }
}
