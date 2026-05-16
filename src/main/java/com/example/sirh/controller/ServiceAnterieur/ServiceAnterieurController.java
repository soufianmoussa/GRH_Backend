package com.example.sirh.controller.ServiceAnterieur;

import com.example.sirh.criteria.ServiceAnterieur.ServiceAnterieurCriteria;
import com.example.sirh.dto.ServiceAnterieur.ServiceAnterieurCreateUpdateRequest;
import com.example.sirh.dto.ServiceAnterieur.ServiceAnterieurDto;
import com.example.sirh.service.ServiceAnterieur.ServiceAnterieurService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/services-anterieurs")
@RequiredArgsConstructor
public class ServiceAnterieurController {

    private final ServiceAnterieurService service;

    @GetMapping
    public Page<ServiceAnterieurDto> getAll(ServiceAnterieurCriteria criteria, Pageable pageable) {
        return service.findAll(criteria, pageable);
    }

    @GetMapping("/{id}")
    public ServiceAnterieurDto getById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    public ServiceAnterieurDto create(@Valid @RequestBody ServiceAnterieurCreateUpdateRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public ServiceAnterieurDto update(@PathVariable Long id,
                                      @Valid @RequestBody ServiceAnterieurCreateUpdateRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
