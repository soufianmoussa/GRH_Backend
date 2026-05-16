package com.example.sirh.controller.ConsultationFormations;

import com.example.sirh.criteria.ConsultationFormations.FormationCriteria;
import com.example.sirh.dto.ConsultationFormations.FormationCreateUpdateRequest;
import com.example.sirh.dto.ConsultationFormations.FormationDto;
import com.example.sirh.service.ConsultationFormations.FormationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/formations")
@RequiredArgsConstructor
public class FormationController {

    private final FormationService service;

    @GetMapping
    public Page<FormationDto> getAll(FormationCriteria criteria, Pageable pageable) {
        return service.findAll(criteria, pageable);
    }

    @GetMapping("/{id}")
    public FormationDto getById(@PathVariable Long id) {
        return service.findById(id);
    }

    @GetMapping("/by-matricule/{matricule}")
    public List<FormationDto> getByMatricule(@PathVariable String matricule) {
        return service.findByMatricule(matricule);
    }

    @PostMapping
    public FormationDto create(@Valid @RequestBody FormationCreateUpdateRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public FormationDto update(@PathVariable Long id,
            @Valid @RequestBody FormationCreateUpdateRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

    @PostMapping(value = "/{id}/certificate", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<FormationDto> uploadCertificate(@PathVariable Long id,
                                                           @RequestPart("file") MultipartFile file) {
        return ResponseEntity.ok(service.uploadCertificate(id, file));
    }

    @DeleteMapping("/{id}/certificate")
    public ResponseEntity<Void> deleteCertificate(@PathVariable Long id) {
        service.deleteCertificate(id);
        return ResponseEntity.noContent().build();
    }
}
