package com.example.sirh.controller.ActeVisa;

import com.example.sirh.criteria.ActeVisa.ActeVisaCriteria;
import com.example.sirh.dto.ActeVisa.ActeVisaCreateUpdateRequest;
import com.example.sirh.dto.ActeVisa.ActeVisaDto;
import com.example.sirh.service.ActeVisa.ActeVisaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/actes-visa")
@RequiredArgsConstructor
public class ActeVisaController {

    private final ActeVisaService service;

    @GetMapping
    public Page<ActeVisaDto> getAll(ActeVisaCriteria criteria, Pageable pageable) {
        return service.findAll(criteria, pageable);
    }

    @GetMapping("/{id}")
    public ActeVisaDto getById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    public ActeVisaDto create(@Valid @RequestBody ActeVisaCreateUpdateRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public ActeVisaDto update(@PathVariable Long id,
                              @Valid @RequestBody ActeVisaCreateUpdateRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
