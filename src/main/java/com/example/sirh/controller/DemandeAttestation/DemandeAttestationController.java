package com.example.sirh.controller.DemandeAttestation;

import com.example.sirh.criteria.DemandeAttestation.DemandeAttestationCriteria;
import com.example.sirh.dto.DemandeAttestation.DemandeAttestationCreateUpdateRequest;
import com.example.sirh.dto.DemandeAttestation.DemandeAttestationDto;
import com.example.sirh.service.DemandeAttestation.DemandeAttestationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/demandes-attestations")
@RequiredArgsConstructor
public class DemandeAttestationController {

    private final DemandeAttestationService service;

    @GetMapping
    public Page<DemandeAttestationDto> getAll(DemandeAttestationCriteria criteria, Pageable pageable) {
        return service.findAll(criteria, pageable);
    }

    @GetMapping("/{id}")
    public DemandeAttestationDto getById(@PathVariable Long id) {
        return service.findById(id);
    }

    @PostMapping
    public DemandeAttestationDto create(@Valid @RequestBody DemandeAttestationCreateUpdateRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public DemandeAttestationDto update(@PathVariable Long id,
                                        @Valid @RequestBody DemandeAttestationCreateUpdateRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}

