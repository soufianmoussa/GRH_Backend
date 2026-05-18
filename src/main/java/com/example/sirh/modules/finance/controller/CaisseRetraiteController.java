package com.example.sirh.modules.finance.controller;


import com.example.sirh.modules.finance.criteria.CaisseRetraiteCriteria;
import com.example.sirh.modules.finance.dto.CaisseRetraiteDto;
import com.example.sirh.modules.finance.service.CaisseRetraiteService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/caisses")
@RequiredArgsConstructor
public class CaisseRetraiteController {

    private final CaisseRetraiteService service;

    @GetMapping
    public List<CaisseRetraiteDto> getAll(CaisseRetraiteCriteria criteria) {
        return service.findAll(criteria);
    }

    @GetMapping("/{id}")
    public CaisseRetraiteDto getById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    public CaisseRetraiteDto create(@RequestBody CaisseRetraiteDto dto) {
        return service.save(dto);
    }

    @PutMapping("/{id}")
    public CaisseRetraiteDto update(@PathVariable Long id, @RequestBody CaisseRetraiteDto dto) {
        return service.update(id, dto);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}