package com.example.sirh.modules.career.controller;

import com.example.sirh.modules.career.criteria.EchelleCriteria;
import com.example.sirh.modules.career.dto.EchelleCreateUpdateRequest;
import com.example.sirh.modules.career.dto.EchelleDto;
import com.example.sirh.modules.career.service.EchelleService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/echelles")
@RequiredArgsConstructor
public class EchelleController {

    private final EchelleService echelleService;

    @GetMapping
    public Page<EchelleDto> getAll(EchelleCriteria criteria, Pageable pageable) {
        return echelleService.findAll(criteria, pageable);
    }

    @GetMapping("/{id}")
    public EchelleDto getById(@PathVariable Long id) {
        return echelleService.findById(id);
    }

    @PostMapping
    public EchelleDto create(@Valid @RequestBody EchelleCreateUpdateRequest request) {
        return echelleService.create(request);
    }

    @PutMapping("/{id}")
    public EchelleDto update(@PathVariable Long id,
                             @Valid @RequestBody EchelleCreateUpdateRequest request) {
        return echelleService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        echelleService.delete(id);
    }

}
