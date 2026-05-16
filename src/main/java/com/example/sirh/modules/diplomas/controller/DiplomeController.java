package com.example.sirh.modules.diplomas.controller;

import com.example.sirh.modules.diplomas.criteria.DiplomeCriteria;
import com.example.sirh.modules.diplomas.dto.DiplomeCreateUpdateRequest;
import com.example.sirh.modules.diplomas.dto.DiplomeDto;
import com.example.sirh.modules.diplomas.service.DiplomeService;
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
@RequestMapping("/api/diplomes")
@RequiredArgsConstructor
public class DiplomeController {

    private final DiplomeService service;

    // GET Page + criteria
    @GetMapping
    public Page<DiplomeDto> getAll(DiplomeCriteria criteria, Pageable pageable) {
        return service.findAll(criteria, pageable);
    }

    @GetMapping("/{id}")
    public DiplomeDto getById(@PathVariable Long id) {
        return service.findById(id);
    }

    @GetMapping("/by-matricule/{matricule}")
    public List<DiplomeDto> getByMatricule(@PathVariable String matricule) {
        return service.findByMatricule(matricule);
    }

    @PostMapping
    public DiplomeDto create(@Valid @RequestBody DiplomeCreateUpdateRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    public DiplomeDto update(@PathVariable Long id,
                             @Valid @RequestBody DiplomeCreateUpdateRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

    @PostMapping(value = "/{id}/scan", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<DiplomeDto> uploadScan(@PathVariable Long id,
                                                  @RequestPart("file") MultipartFile file) {
        return ResponseEntity.ok(service.uploadScan(id, file));
    }

    @DeleteMapping("/{id}/scan")
    public ResponseEntity<Void> deleteScan(@PathVariable Long id) {
        service.deleteScan(id);
        return ResponseEntity.noContent().build();
    }
}
