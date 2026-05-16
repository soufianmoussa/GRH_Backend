package com.example.sirh.controller.Anciennetes;

import com.example.sirh.criteria.Anciennetes.AncienneteCriteria;
import com.example.sirh.dto.Anciennetes.AncienneteCreateUpdateRequest;
import com.example.sirh.dto.Anciennetes.AncienneteDto;
import com.example.sirh.service.Anciennetes.AncienneteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/anciennetes")
@RequiredArgsConstructor
public class AncienneteController {

    private final AncienneteService service;

    @GetMapping
    public Page<AncienneteDto> getAll(AncienneteCriteria criteria, Pageable pageable) {
        return service.findAll(criteria, pageable);
    }

    @GetMapping("/{id}")
    public AncienneteDto getById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    public AncienneteDto create(@Valid @RequestBody AncienneteCreateUpdateRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public AncienneteDto update(@PathVariable Long id,
                                @Valid @RequestBody AncienneteCreateUpdateRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
